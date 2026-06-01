package com.farmstay.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatExportVO {

    private String date;

    private Integer orderCount;

    private BigDecimal revenue;

    private Integer reservationCount;

    private Integer dineInCount;

    /** CSV 表头 */
    public static String csvHeader() {
        return "日期,订单数,营业额（元）,预订数,到店数";
    }

    /** CSV 一行数据 */
    public String toCsvRow() {
        return String.join(",",
                date != null ? date : "",
                String.valueOf(orderCount != null ? orderCount : 0),
                revenue != null ? revenue.toPlainString() : "0",
                String.valueOf(reservationCount != null ? reservationCount : 0),
                String.valueOf(dineInCount != null ? dineInCount : 0)
        );
    }
}
