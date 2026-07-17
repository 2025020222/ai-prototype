package com.linxian.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
public class BindRequest {
    @NotBlank(message = "绑定类型不能为空")
    @Pattern(regexp = "^(realName|phone)$", message = "绑定类型须为 realName 或 phone")
    private String type;

    @NotBlank(message = "绑定值不能为空")
    private String value;
}
