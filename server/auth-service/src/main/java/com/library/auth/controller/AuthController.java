package com.library.auth.controller;

import com.library.auth.dto.LoginDTO;
import com.library.auth.dto.LoginVO;
import com.library.auth.dto.RegisterDTO;
import com.library.auth.entity.User;
import com.library.auth.service.AuthService;
import com.library.auth.service.UserService;
import com.library.common.PageResult;
import com.library.common.Result;
import com.library.common.constant.SystemConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success("注册成功");
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success("登录成功", vo);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        String userIdStr = request.getHeader(SystemConstants.HEADER_USER_ID);
        if (userIdStr != null) {
            authService.logout(Long.valueOf(userIdStr));
        }
        return Result.success("退出成功");
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/users/me")
    public Result<User> currentUser(HttpServletRequest request) {
        String userIdStr = request.getHeader(SystemConstants.HEADER_USER_ID);
        if (userIdStr == null) {
            return Result.unauthorized("未登录");
        }
        User user = authService.getUserById(Long.valueOf(userIdStr));
        user.setPassword(null); // 脱敏
        return Result.success(user);
    }

    /**
     * 修改个人信息
     */
    @PutMapping("/users/me")
    public Result<?> updateMe(@RequestBody User user, HttpServletRequest request) {
        String userIdStr = request.getHeader(SystemConstants.HEADER_USER_ID);
        if (userIdStr == null) {
            return Result.unauthorized("未登录");
        }
        userService.updateUser(Long.valueOf(userIdStr), user.getNickname());
        return Result.success("修改成功");
    }

    /**
     * 修改密码
     */
    @PutMapping("/users/me/password")
    public Result<?> changePassword(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String userIdStr = request.getHeader(SystemConstants.HEADER_USER_ID);
        if (userIdStr == null) {
            return Result.unauthorized("未登录");
        }
        userService.changePassword(Long.valueOf(userIdStr), body.get("oldPassword"), body.get("newPassword"));
        return Result.success("密码修改成功");
    }

    /**
     * 管理员 - 获取用户列表
     */
    @GetMapping("/users")
    public Result<PageResult<User>> listUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        PageResult<User> result = userService.listUsers(pageNum, pageSize, keyword);
        // 脱敏
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    /**
     * 管理员 - 更新用户状态
     */
    @PutMapping("/users/{id}/status")
    public Result<?> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success("更新成功");
    }

    /**
     * Feign 内部调用 - 根据ID获取用户
     */
    @GetMapping("/feign/users/{id}")
    public User getUserById(@PathVariable Long id) {
        return authService.getUserById(id);
    }
}
