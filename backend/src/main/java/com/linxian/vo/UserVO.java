package com.linxian.vo;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class UserVO {
    private Long userId;
    private String account;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String realName;
    private Boolean phoneBound;
    private String phoneMask;
    private BigDecimal balance;
    private String token;
    private String expireAt;
}
