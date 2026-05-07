package com.hotel.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class CheckInDTO {
    @NotBlank(message = "客人姓名不能为空")
    private String guestName;

    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$",
             message = "身份证号格式不正确")
    private String idCard;

    private String phone;

    @NotNull(message = "请选择房间")
    private Long roomId;

    @NotNull(message = "请输入入住天数")
    @Min(value = 1, message = "入住天数至少为1天")
    private Integer plannedDays;
}
