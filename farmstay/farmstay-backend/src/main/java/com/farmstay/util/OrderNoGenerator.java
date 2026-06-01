package com.farmstay.util;

import com.farmstay.common.constants.RedisKeys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderNoGenerator {

    private final StringRedisTemplate stringRedisTemplate;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int SEQ_TTL_DAYS = 2;

    /**
     * 生成订单号：yyyyMMdd + Redis INCR 6位自增序号
     * <p>
     * 示例：20260530000001
     */
    public String generate() {
        String date = LocalDate.now().format(DATE_FORMAT);
        String key = RedisKeys.ORDER_SEQ_PREFIX + date;

        Long seq = stringRedisTemplate.opsForValue().increment(key);
        if (seq == null) {
            log.error("Redis INCR 失败，使用时间戳回退");
            String fallback = String.format("%s%06d", date, System.currentTimeMillis() % 1_000_000);
            return fallback;
        }

        // 首次创建时设置 TTL
        if (seq == 1) {
            stringRedisTemplate.expire(key, SEQ_TTL_DAYS, TimeUnit.DAYS);
        }

        // 序号超 6 位时仍返回（正常营业单日不会达到 100 万单）
        String orderNo = String.format("%s%06d", date, seq);
        log.debug("生成订单号: {}", orderNo);
        return orderNo;
    }
}
