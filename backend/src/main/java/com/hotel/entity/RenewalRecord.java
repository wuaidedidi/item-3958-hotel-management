package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("renewal_record")
public class RenewalRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long checkInId;

    private Integer extraDays;

    private BigDecimal extraDeposit;

    private LocalDateTime newExpectedCheckoutTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String guestName;

    @TableField(exist = false)
    private String roomNumber;
}
