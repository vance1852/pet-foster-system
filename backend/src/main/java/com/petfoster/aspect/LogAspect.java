package com.petfoster.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.petfoster.annotation.Log;
import com.petfoster.entity.OperationLog;
import com.petfoster.mapper.OperationLogMapper;
import com.petfoster.util.UserContext;
import javax.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Aspect
@Component
public class LogAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);
    
    // 敏感字段列表，这些字段在日志中会被脱敏
    private static final Set<String> SENSITIVE_FIELDS = new HashSet<>(Arrays.asList(
            "password", "oldPassword", "newPassword", "token", "secret", "credential"
    ));
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Pointcut("@annotation(com.petfoster.annotation.Log)")
    public void logPointcut() {}
    
    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(UserContext.getUserId());
        operationLog.setUsername(UserContext.getUsername());
        
        // 获取方法信息
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);
        
        operationLog.setOperation(logAnnotation.value());
        operationLog.setMethod(point.getTarget().getClass().getName() + "." + method.getName());
        
        // 获取请求参数（脱敏处理）
        try {
            Object[] args = point.getArgs();
            String[] paramNames = signature.getParameterNames();
            if (args != null && args.length > 0) {
                String params = sanitizeParams(args, paramNames);
                operationLog.setParams(params.length() > 2000 ? params.substring(0, 2000) : params);
            }
        } catch (Exception e) {
            logger.warn("记录参数失败", e);
        }
        
        // 获取IP
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                operationLog.setIp(getIpAddress(request));
            }
        } catch (Exception e) {
            logger.warn("获取IP失败", e);
        }
        
        Object result = null;
        try {
            result = point.proceed();
            operationLog.setResult(1);
        } catch (Throwable e) {
            operationLog.setResult(0);
            operationLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            operationLog.setCostTime(System.currentTimeMillis() - startTime);
            try {
                operationLogMapper.insert(operationLog);
            } catch (Exception e) {
                logger.error("保存操作日志失败", e);
            }
        }
        
        return result;
    }
    
    /**
     * 对参数进行脱敏处理
     */
    private String sanitizeParams(Object[] args, String[] paramNames) {
        try {
            ObjectNode resultNode = objectMapper.createObjectNode();
            
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                String paramName = (paramNames != null && i < paramNames.length) ? paramNames[i] : "arg" + i;
                
                if (arg == null) {
                    resultNode.putNull(paramName);
                    continue;
                }
                
                // 检查参数名是否为敏感字段
                if (isSensitiveField(paramName)) {
                    resultNode.put(paramName, "******");
                    continue;
                }
                
                // 对对象类型参数进行深度脱敏
                String jsonStr = objectMapper.writeValueAsString(arg);
                Object jsonObj = objectMapper.readValue(jsonStr, Object.class);
                Object sanitized = sanitizeObject(jsonObj);
                resultNode.set(paramName, objectMapper.valueToTree(sanitized));
            }
            
            return objectMapper.writeValueAsString(resultNode);
        } catch (Exception e) {
            logger.warn("参数脱敏失败", e);
            return "[脱敏处理失败]";
        }
    }
    
    /**
     * 递归脱敏对象中的敏感字段
     */
    @SuppressWarnings("unchecked")
    private Object sanitizeObject(Object obj) {
        if (obj instanceof java.util.Map) {
            java.util.Map<String, Object> map = (java.util.Map<String, Object>) obj;
            java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
            for (java.util.Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                if (isSensitiveField(key)) {
                    result.put(key, "******");
                } else {
                    result.put(key, sanitizeObject(entry.getValue()));
                }
            }
            return result;
        } else if (obj instanceof java.util.List) {
            java.util.List<Object> list = (java.util.List<Object>) obj;
            java.util.List<Object> result = new java.util.ArrayList<>();
            for (Object item : list) {
                result.add(sanitizeObject(item));
            }
            return result;
        }
        return obj;
    }
    
    /**
     * 判断字段名是否为敏感字段
     */
    private boolean isSensitiveField(String fieldName) {
        if (fieldName == null) {
            return false;
        }
        String lowerName = fieldName.toLowerCase();
        for (String sensitive : SENSITIVE_FIELDS) {
            if (lowerName.contains(sensitive.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
    
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
