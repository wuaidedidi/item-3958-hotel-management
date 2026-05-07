package com.hotel.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class ConsumptionDTO {
    @NotNull(message = "入住记录ID不能为空")
    private Long checkInId;

    @NotBlank(message = "消费类别不能为空")
    private String category;

    private String description;

    @NotNull(message = "消费金额不能为空")
    @DecimalMin(value = "0.01", message = "消费金额必须大于0")
    private BigDecimal amount;
}
