package com.farmstay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_table_info")
public class TableInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String tableNo;

    private Integer capacity;

    private String area;

    private String qrCode;

    /** 1=空闲，0=用餐中，-1=停用 */
    private Integer status;

    private Integer sort;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
