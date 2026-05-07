package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("check_in_record")
public class CheckInRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String guestName;

    private String idCard;

    private String phone;

    private Long roomId;

    private String roomNumber;

    private String roomTypeName;

    private BigDecimal checkInPrice;

    private Integer plannedDays;

    private BigDecimal deposit;

    private BigDecimal depositBalance;

    private LocalDateTime checkInTime;

    private LocalDateTime expectedCheckoutTime;

    private LocalDateTime actualCheckoutTime;

    private String status;

    private BigDecimal totalConsumption;

    private BigDecimal refundAmount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
