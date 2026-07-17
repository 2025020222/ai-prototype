package com.linxian.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_user")
public class UserEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String account;
    private String password;
    private String nickname;
    private String avatar;
    /** 性别：0-未知 1-男 2-女 */
    private Integer gender;
    private String realName;
    private String phone;
    private BigDecimal balance;
    /** 角色：CONSUMER/ADMIN/VERIFIER */
    private String role;
    /** 状态：1-正常 0-禁用 */
    private Integer status;
    private LocalDateTime lastLoginAt;
    private String loginIp;
    /** 登录失败计数，成功后归零 */
    private Integer loginFailCount;
    /** 锁定截止时间，NULL 表示未锁定 */
    private LocalDateTime lockedUntil;
    /** 密码最近修改时间 */
    private LocalDateTime passwordUpdatedAt;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
