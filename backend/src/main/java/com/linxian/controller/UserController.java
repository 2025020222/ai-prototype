package com.linxian.controller;

import com.linxian.common.Result;
import com.linxian.dto.*;
import com.linxian.service.UserService;
import com.linxian.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "C端-用户", description = "消费者注册/登录/个人信息管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody RegisterRequest req) {
        UserVO vo = userService.register(req);
        return Result.ok(vo, "注册成功");
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<UserVO> login(@RequestBody LoginRequest req) {
        UserVO vo = userService.login(req);
        return Result.ok(vo, "登录成功");
    }

    @Operation(summary = "获取个人信息")
    @GetMapping("/profile")
    public Result<UserVO> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserVO vo = userService.getProfile(userId);
        return Result.ok(vo);
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(HttpServletRequest request,
                                         @RequestBody UpdateProfileRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        UserVO vo = userService.updateProfile(userId, req);
        return Result.ok(vo, "信息更新成功");
    }

    @Operation(summary = "绑定姓名/手机号")
    @PutMapping("/bind")
    public Result<UserVO> bind(HttpServletRequest request,
                               @Validated @RequestBody BindRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        UserVO vo = userService.bind(userId, req);
        return Result.ok(vo, "绑定成功");
    }

    @Operation(summary = "校验登录态")
    @GetMapping("/check")
    public Result<Map<String, Object>> check(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean valid = userService.checkToken(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("valid", valid);
        result.put("userId", userId);
        return Result.ok(result);
    }
}
