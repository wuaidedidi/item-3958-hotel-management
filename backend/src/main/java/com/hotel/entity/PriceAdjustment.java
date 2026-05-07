package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("price_adjustment")
public class PriceAdjustment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roomTypeId;

    private BigDecimal oldPrice;

    private BigDecimal newPrice;

    private String reason;

    private String operator;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String roomTypeName;
}
