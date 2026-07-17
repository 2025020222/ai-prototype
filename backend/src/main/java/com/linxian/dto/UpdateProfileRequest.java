package com.linxian.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String nickname;
    /** 0-未知 1-男 2-女 */
    private Integer gender;
}
