package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.dto.LoginRequest;
import com.petfoster.dto.LoginResponse;
import com.petfoster.dto.RegisterRequest;
import com.petfoster.entity.User;

public interface UserService {
    
    LoginResponse login(LoginRequest request);
    
    void register(RegisterRequest request);
    
    User getById(Long userId);
    
    User getByUsername(String username);
    
    void update(User user);
    
    void delete(Long userId);
    
    PageResult<User> getList(String username, String phone, String role, Integer pageNum, Integer pageSize);
    
    void changePassword(Long userId, String oldPassword, String newPassword);
    
    void resetPassword(Long userId, String newPassword);
}
