package com.petfoster.controller;

import com.petfoster.annotation.Log;
import com.petfoster.annotation.RequireAdmin;
import com.petfoster.common.Constants;
import com.petfoster.common.PageResult;
import com.petfoster.common.Result;
import com.petfoster.dto.ChangePasswordRequest;
import com.petfoster.dto.LoginRequest;
import com.petfoster.dto.LoginResponse;
import com.petfoster.dto.RegisterRequest;
import com.petfoster.entity.User;
import com.petfoster.service.UserService;
import com.petfoster.util.UserContext;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.success("登录成功", response);
    }
    
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return Result.success("注册成功", null);
    }
    
    @GetMapping("/info")
    public Result<User> getInfo() {
        Long userId = UserContext.getUserId();
        User user = userService.getById(userId);
        return Result.success(user);
    }
    
    @Log("更新用户信息")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody User user) {
        Long currentUserId = UserContext.getUserId();
        String role = UserContext.getRole();
        
        // 检查是否试图禁用admin账号
        if (user.getStatus() != null && user.getStatus() == 0) {
            User targetUser = userService.getById(user.getUserId());
            if (targetUser != null && "admin".equals(targetUser.getUsername())) {
                return Result.error("admin账号不能被禁用");
            }
        }
        
        // 普通用户只能修改自己的信息
        if (!Constants.ROLE_ADMIN.equals(role)) {
            user.setUserId(currentUserId);
            user.setRole(null); // 不允许修改角色
            user.setStatus(null); // 不允许修改状态
        } else {
            // 管理员不能禁用自己
            if (currentUserId.equals(user.getUserId()) && user.getStatus() != null && user.getStatus() == 0) {
                return Result.error("不能禁用自己的账号");
            }
        }
        
        userService.update(user);
        return Result.success();
    }
    
    @RequireAdmin
    @GetMapping("/list")
    public Result<PageResult<User>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<User> result = userService.getList(username, phone, role, pageNum, pageSize);
        return Result.success(result);
    }
    
    @RequireAdmin
    @Log("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        User user = userService.getById(id);
        if (user != null && "admin".equals(user.getUsername())) {
            return Result.error("admin账号不能被删除");
        }
        userService.delete(id);
        return Result.success();
    }
    
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Long userId = UserContext.getUserId();
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        return Result.success("密码修改成功", null);
    }
    
    @RequireAdmin
    @PutMapping("/reset-password")
    public Result<Void> resetPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            return Result.error("密码长度需要6-20位");
        }
        userService.resetPassword(userId, newPassword);
        return Result.success("密码重置成功", null);
    }
}
