package com.hotel.dto;

import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class RenewalDTO {
    @NotNull(message = "入住记录ID不能为空")
    private Long checkInId;

    @NotNull(message = "续住天数不能为空")
    @Min(value = 1, message = "续住天数至少为1天")
    private Integer extraDays;

    private BigDecimal extraDeposit;
}
