package com.farmstay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.TableDTO;
import com.farmstay.entity.Order;
import com.farmstay.entity.TableInfo;
import com.farmstay.mapper.OrderMapper;
import com.farmstay.mapper.TableInfoMapper;
import com.farmstay.service.TableService;
import com.farmstay.util.CosUtil;
import com.farmstay.util.WechatAccessTokenUtil;
import com.farmstay.vo.TableVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class TableServiceImpl implements TableService {

    private final TableInfoMapper tableInfoMapper;
    private final OrderMapper orderMapper;
    private final WechatAccessTokenUtil wechatAccessTokenUtil;
    private final CosUtil cosUtil;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 订单终态：这些状态视为已完成，允许删除桌位 */
    private static final Set<String> TERMINAL_STATUSES = Set.of("COMPLETED", "SETTLED", "CANCELLED");

    private static final String WX_QRCODE_URL =
            "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=";

    @Override
    public List<TableVO> list(String area, Integer status, Integer minCapacity) {
        LambdaQueryWrapper<TableInfo> wrapper = new LambdaQueryWrapper<>();

        if (area != null && !area.isBlank()) {
            wrapper.eq(TableInfo::getArea, area);
        }
        if (status != null) {
            wrapper.eq(TableInfo::getStatus, status);
        }
        if (minCapacity != null) {
            wrapper.ge(TableInfo::getCapacity, minCapacity);
        }

        wrapper.orderByAsc(TableInfo::getArea, TableInfo::getSort);

        return tableInfoMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    @Transactional
    public void save(TableDTO dto) {
        // 桌号唯一校验
        Long count = tableInfoMapper.selectCount(
                new LambdaQueryWrapper<TableInfo>().eq(TableInfo::getTableNo, dto.getTableNo())
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.TABLE_NO_EXISTS,
                    "桌号 [" + dto.getTableNo() + "] 已存在");
        }

        TableInfo table = new TableInfo();
        BeanUtil.copyProperties(dto, table);
        table.setStatus(1); // 默认空闲
        if (table.getSort() == null) {
            table.setSort(0);
        }
        tableInfoMapper.insert(table);
        log.info("新增桌位: id={}, tableNo={}", table.getId(), table.getTableNo());
    }

    @Override
    @Transactional
    public void update(Long id, TableDTO dto) {
        TableInfo table = tableInfoMapper.selectById(id);
        if (table == null) {
            throw new BusinessException(ErrorCode.TABLE_NOT_FOUND);
        }

        // 不允许修改 table_no，仅更新其他字段
        table.setCapacity(dto.getCapacity());
        table.setArea(dto.getArea());
        if (dto.getSort() != null) {
            table.setSort(dto.getSort());
        }
        tableInfoMapper.updateById(table);
        log.info("更新桌位: id={}", id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TableInfo table = tableInfoMapper.selectById(id);
        if (table == null) {
            throw new BusinessException(ErrorCode.TABLE_NOT_FOUND);
        }

        // 校验是否有进行中的订单
        Long activeCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getTableId, id)
                        .notIn(Order::getStatus, TERMINAL_STATUSES)
        );
        if (activeCount > 0) {
            throw new BusinessException(ErrorCode.TABLE_IN_USE,
                    "桌位 [" + table.getTableNo() + "] 有 " + activeCount + " 个进行中的订单，无法删除");
        }

        tableInfoMapper.deleteById(id);
        log.info("删除桌位: id={}, tableNo={}", id, table.getTableNo());
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        TableInfo table = tableInfoMapper.selectById(id);
        if (table == null) {
            throw new BusinessException(ErrorCode.TABLE_NOT_FOUND);
        }
        table.setStatus(status);
        tableInfoMapper.updateById(table);
        log.info("切换桌位状态: id={}, tableNo={}, status={}", id, table.getTableNo(), status);
    }

    @Override
    @Transactional
    public String generateQrCode(Long id) {
        TableInfo table = tableInfoMapper.selectById(id);
        if (table == null) {
            throw new BusinessException(ErrorCode.TABLE_NOT_FOUND);
        }

        // 1. 获取 access_token
        String accessToken = wechatAccessTokenUtil.getAccessToken();

        // 2. 构建请求体
        JSONObject body = JSONUtil.createObj()
                .set("scene", "tableId=" + id.toString())
                .set("width", 280);

        // 3. 调用微信 getUnlimitedQRCode 接口
        String url = WX_QRCODE_URL + accessToken;
        log.info("请求微信小程序码: tableId={}", id);

        HttpResponse response = HttpRequest.post(url)
                .body(body.toString())
                .execute();

        if (!response.isOk()) {
            log.error("微信小程序码请求失败: status={}, body={}",
                    response.getStatus(), response.body());
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "生成小程序码失败");
        }

        // 微信接口在失败时返回 JSON，成功时返回二进制图片
        String contentType = response.header("Content-Type");
        if (contentType != null && contentType.contains("application/json")) {
            JSONObject errJson = JSONUtil.parseObj(response.body());
            if (errJson.containsKey("errcode") && errJson.getInt("errcode") != 0) {
                log.error("微信小程序码接口返回错误: errcode={}, errmsg={}",
                        errJson.getInt("errcode"), errJson.getStr("errmsg"));
                throw new BusinessException(ErrorCode.INTERNAL_ERROR,
                        "生成小程序码失败: " + errJson.getStr("errmsg"));
            }
        }

        // 4. 上传到 COS
        String qrUrl = cosUtil.uploadBytes(response.bodyBytes(), "qrcode", "png");

        // 5. 更新桌位表
        table.setQrCode(qrUrl);
        tableInfoMapper.updateById(table);

        log.info("桌位二维码已生成: id={}, tableNo={}, qrUrl={}", id, table.getTableNo(), qrUrl);
        return qrUrl;
    }

    private TableVO toVO(TableInfo table) {
        TableVO vo = new TableVO();
        BeanUtil.copyProperties(table, vo);
        vo.setCreatedAt(table.getCreatedAt() != null
                ? table.getCreatedAt().format(DATE_FMT) : null);
        return vo;
    }
}
