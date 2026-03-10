package com.petfoster.service.impl;

import com.petfoster.common.BusinessException;
import com.petfoster.common.Constants;
import com.petfoster.common.PageResult;
import com.petfoster.dto.LoginRequest;
import com.petfoster.dto.LoginResponse;
import com.petfoster.dto.RegisterRequest;
import com.petfoster.entity.User;
import com.petfoster.mapper.UserMapper;
import com.petfoster.service.UserService;
import com.petfoster.util.JwtUtil;
import com.petfoster.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == Constants.STATUS_DISABLED) {
            throw new BusinessException("账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());
        logger.info("用户登录成功: {}", user.getUsername());
        return new LoginResponse(token, user);
    }
    
    @Override
    @Transactional
    public void register(RegisterRequest request) {
        User existing = userMapper.selectByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setAddress(request.getAddress());
        user.setRole(Constants.ROLE_USER);
        user.setStatus(Constants.STATUS_ENABLED);
        
        userMapper.insert(user);
        logger.info("用户注册成功: {}", user.getUsername());
    }
    
    @Override
    public User getById(Long userId) {
        return userMapper.selectById(userId);
    }
    
    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    @Override
    @Transactional
    public void update(User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userMapper.update(user);
        logger.info("用户信息更新: userId={}", user.getUserId());
    }
    
    @Override
    @Transactional
    public void delete(Long userId) {
        userMapper.deleteById(userId);
        logger.info("用户删除: userId={}", userId);
    }
    
    @Override
    public PageResult<User> getList(String username, String phone, String role, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<User> list = userMapper.selectList(username, phone, role, offset, pageSize);
        Long total = userMapper.selectCount(username, phone, role);
        return new PageResult<>(list, total, pageNum, pageSize);
    }
    
    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        userMapper.updatePassword(userId, PasswordUtil.encode(newPassword));
        logger.info("用户修改密码: userId={}", userId);
    }
    
    @Override
    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        userMapper.updatePassword(userId, PasswordUtil.encode(newPassword));
        logger.info("管理员重置用户密码: userId={}", userId);
    }
}
