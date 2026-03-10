package com.petfoster.config;

import com.petfoster.common.BusinessException;
import com.petfoster.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        logger.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String message = fieldErrors.isEmpty() ? "参数校验失败" : fieldErrors.get(0).getDefaultMessage();
        logger.warn("参数校验失败: {}", message);
        return Result.error(400, message);
    }
    
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String message = fieldErrors.isEmpty() ? "参数绑定失败" : fieldErrors.get(0).getDefaultMessage();
        logger.warn("参数绑定失败: {}", message);
        return Result.error(400, message);
    }
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        logger.warn("数据完整性异常: {}", e.getMessage());
        Throwable cause = e.getCause();
        if (cause instanceof SQLIntegrityConstraintViolationException) {
            String msg = cause.getMessage();
            if (msg != null && msg.contains("foreign key")) {
                // 根据外键名称判断具体错误
                if (msg.contains("fk_pet_owner")) {
                    return Result.error("删除失败：该用户下存在宠物信息，请先删除宠物");
                } else if (msg.contains("fk_order_pet")) {
                    return Result.error("删除失败：该宠物存在寄养订单，请先删除相关订单");
                } else if (msg.contains("fk_order_user")) {
                    return Result.error("删除失败：该用户存在寄养订单，请先删除相关订单");
                } else if (msg.contains("fk_order_room")) {
                    return Result.error("删除失败：该房间存在寄养订单，请先删除相关订单");
                } else if (msg.contains("fk_os_service")) {
                    return Result.error("删除失败：该服务已被订单使用，无法删除");
                } else if (msg.contains("fk_record_order")) {
                    return Result.error("删除失败：该订单存在日常记录，请先删除相关记录");
                }
                return Result.error("删除失败：存在关联数据，无法删除");
            } else if (msg != null && msg.contains("Duplicate")) {
                return Result.error("数据已存在，请勿重复添加");
            }
        }
        return Result.error("数据操作失败，请检查数据是否被其他记录引用");
    }
    
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        logger.error("系统异常: {}", e.getMessage(), e);
        return Result.error("系统繁忙，请稍后重试");
    }
}
