package com.petfoster.interceptor;

import com.petfoster.annotation.RequireAdmin;
import com.petfoster.common.BusinessException;
import com.petfoster.common.Constants;
import com.petfoster.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        
        // 检查方法或类上是否有 @RequireAdmin 注解
        RequireAdmin methodAnnotation = handlerMethod.getMethodAnnotation(RequireAdmin.class);
        RequireAdmin classAnnotation = handlerMethod.getBeanType().getAnnotation(RequireAdmin.class);
        
        if (methodAnnotation != null || classAnnotation != null) {
            String role = UserContext.getRole();
            if (!Constants.ROLE_ADMIN.equals(role)) {
                throw new BusinessException(403, "无权限操作，需要管理员权限");
            }
        }
        
        return true;
    }
}
