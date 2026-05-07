package com.hotel.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class PriceAdjustDTO {
    @NotNull(message = "房间类型ID不能为空")
    private Long roomTypeId;

    @NotNull(message = "新价格不能为空")
    @DecimalMin(value = "1.00", message = "价格必须大于0")
    private BigDecimal newPrice;

    private String reason;
}
