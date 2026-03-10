package com.petfoster.config;

import com.petfoster.entity.User;
import com.petfoster.mapper.UserMapper;
import com.petfoster.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements InitializingBean {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public void afterPropertiesSet() {
        initAdminUser();
        initTestUser();
    }
    
    private void initAdminUser() {
        User admin = userMapper.selectByUsername("admin");
        if (admin != null) {
            // 更新密码为正确的加密格式
            String encodedPassword = PasswordUtil.encode("admin123");
            admin.setPassword(encodedPassword);
            userMapper.update(admin);
            logger.info("管理员密码已更新");
        }
    }
    
    private void initTestUser() {
        User testUser = userMapper.selectByUsername("testuser");
        if (testUser != null) {
            // 更新密码为正确的加密格式
            String encodedPassword = PasswordUtil.encode("user123");
            testUser.setPassword(encodedPassword);
            userMapper.update(testUser);
            logger.info("测试用户密码已更新");
        }
    }
}
