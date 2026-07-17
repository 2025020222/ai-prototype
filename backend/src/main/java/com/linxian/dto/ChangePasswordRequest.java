package com.linxian.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class ChangePasswordRequest {
    @NotBlank(message = "请输入原密码")
    private String oldPassword;

    @NotBlank(message = "请输入新密码")
    @Size(min = 6, max = 20, message = "密码长度 6-20 位，需包含字母和数字")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).+$", message = "密码长度 6-20 位，需包含字母和数字")
    private String newPassword;

    @NotBlank(message = "请确认新密码")
    private String confirmPassword;
}
