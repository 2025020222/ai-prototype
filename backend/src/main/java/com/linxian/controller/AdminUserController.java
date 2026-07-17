package com.linxian.controller;

import com.linxian.common.Result;
import com.linxian.dto.AdminLoginRequest;
import com.linxian.dto.ChangePasswordRequest;
import com.linxian.service.AdminUserService;
import com.linxian.vo.AdminInfoVO;
import com.linxian.vo.AdminLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "B端-账号管理", description = "管理员登录/修改密码/获取当前管理员信息")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "管理员登录（公开接口）")
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@Validated @RequestBody AdminLoginRequest req) {
        AdminLoginVO vo = adminUserService.login(req);
        return Result.ok(vo, "登录成功");
    }

    @Operation(summary = "修改密码（需 JWT + ADMIN 角色）")
    @PostMapping("/change-password")
    public Result<Void> changePassword(HttpServletRequest request,
                                       @Validated @RequestBody ChangePasswordRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        adminUserService.changePassword(userId, req);
        return Result.ok(null, "密码修改成功，请重新登录");
    }

    @Operation(summary = "获取当前管理员信息（需 JWT + ADMIN 角色）")
    @GetMapping("/current")
    public Result<AdminInfoVO> getCurrentAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        AdminInfoVO vo = adminUserService.getCurrentAdmin(userId);
        return Result.ok(vo);
    }
}
