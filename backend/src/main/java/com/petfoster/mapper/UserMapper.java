package com.petfoster.mapper;

import com.petfoster.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserMapper {
    
    int insert(User user);
    
    int update(User user);
    
    int deleteById(@Param("userId") Long userId);
    
    User selectById(@Param("userId") Long userId);
    
    User selectByUsername(@Param("username") String username);
    
    List<User> selectList(@Param("username") String username, 
                          @Param("phone") String phone,
                          @Param("role") String role,
                          @Param("offset") Integer offset, 
                          @Param("limit") Integer limit);
    
    Long selectCount(@Param("username") String username, 
                     @Param("phone") String phone,
                     @Param("role") String role);
    
    int updatePassword(@Param("userId") Long userId, @Param("password") String password);
}
