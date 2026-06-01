package com.farmstay.service;

import com.farmstay.dto.TableDTO;
import com.farmstay.vo.TableVO;

import java.util.List;

public interface TableService {

    /**
     * 桌位列表，支持按区域/状态/容量筛选，全量返回
     */
    List<TableVO> list(String area, Integer status, Integer minCapacity);

    /**
     * 新增桌位，table_no 唯一校验
     */
    void save(TableDTO dto);

    /**
     * 修改桌位，不允许修改 table_no
     */
    void update(Long id, TableDTO dto);

    /**
     * 删除桌位，校验无进行中订单
     */
    void delete(Long id);

    /**
     * 切换桌位状态（0=停用，1=启用）
     */
    void updateStatus(Long id, Integer status);

    /**
     * 生成小程序码并上传至 COS，更新桌位 qr_code
     *
     * @return 生成的二维码 URL
     */
    String generateQrCode(Long id);
}
