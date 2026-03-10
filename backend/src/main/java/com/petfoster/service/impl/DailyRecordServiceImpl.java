package com.petfoster.service.impl;

import com.petfoster.common.BusinessException;
import com.petfoster.common.PageResult;
import com.petfoster.entity.DailyRecord;
import com.petfoster.entity.FosterOrder;
import com.petfoster.mapper.DailyRecordMapper;
import com.petfoster.mapper.FosterOrderMapper;
import com.petfoster.service.DailyRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyRecordServiceImpl implements DailyRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(DailyRecordServiceImpl.class);
    
    @Autowired
    private DailyRecordMapper dailyRecordMapper;
    
    @Autowired
    private FosterOrderMapper fosterOrderMapper;
    
    @Override
    @Transactional
    public void add(DailyRecord record) {
        FosterOrder order = fosterOrderMapper.selectById(record.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        // 权限校验：管理员或订单主人才可以添加记录
        String role = com.petfoster.util.UserContext.getRole();
        Long currentUserId = com.petfoster.util.UserContext.getUserId();
        if (!com.petfoster.common.Constants.ROLE_ADMIN.equals(role) && !order.getUserId().equals(currentUserId)) {
            throw new BusinessException("无权操作此订单的日常记录");
        }
        
        // 检查是否已有当天记录
        DailyRecord existing = dailyRecordMapper.selectByOrderIdAndDate(record.getOrderId(), record.getRecordDate());
        if (existing != null) {
            throw new BusinessException("该日期已有记录");
        }
        
        dailyRecordMapper.insert(record);
        logger.info("添加日常记录: recordId={}, orderId={}", record.getRecordId(), record.getOrderId());
    }
    
    @Override
    @Transactional
    public void update(DailyRecord record) {
        DailyRecord existing = dailyRecordMapper.selectById(record.getRecordId());
        if (existing == null) {
            throw new BusinessException("记录不存在");
        }
        
        // 权限校验：管理员或订单主人才可以更新记录
        FosterOrder order = fosterOrderMapper.selectById(existing.getOrderId());
        String role = com.petfoster.util.UserContext.getRole();
        Long currentUserId = com.petfoster.util.UserContext.getUserId();
        if (!com.petfoster.common.Constants.ROLE_ADMIN.equals(role) && !order.getUserId().equals(currentUserId)) {
            throw new BusinessException("无权操作此订单的日常记录");
        }
        
        dailyRecordMapper.update(record);
        logger.info("更新日常记录: recordId={}", record.getRecordId());
    }
    
    @Override
    @Transactional
    public void delete(Long recordId) {
        DailyRecord existing = dailyRecordMapper.selectById(recordId);
        if (existing == null) {
            throw new BusinessException("记录不存在");
        }
        
        // 权限校验：管理员或订单主人才可以删除记录
        FosterOrder order = fosterOrderMapper.selectById(existing.getOrderId());
        String role = com.petfoster.util.UserContext.getRole();
        Long currentUserId = com.petfoster.util.UserContext.getUserId();
        if (!com.petfoster.common.Constants.ROLE_ADMIN.equals(role) && !order.getUserId().equals(currentUserId)) {
            throw new BusinessException("无权操作此订单的日常记录");
        }
        
        dailyRecordMapper.deleteById(recordId);
        logger.info("删除日常记录: recordId={}", recordId);
    }
    
    @Override
    public DailyRecord getById(Long recordId) {
        DailyRecord record = dailyRecordMapper.selectById(recordId);
        if (record != null) {
            // 权限校验：管理员或订单主人才可以查看记录
            FosterOrder order = fosterOrderMapper.selectById(record.getOrderId());
            String role = com.petfoster.util.UserContext.getRole();
            Long currentUserId = com.petfoster.util.UserContext.getUserId();
            if (!com.petfoster.common.Constants.ROLE_ADMIN.equals(role) && !order.getUserId().equals(currentUserId)) {
                throw new BusinessException("无权查看此记录");
            }
        }
        return record;
    }
    
    @Override
    public List<DailyRecord> getByOrderId(Long orderId) {
        // 权限校验：管理员或订单主人才可以查看订单的所有记录
        FosterOrder order = fosterOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        String role = com.petfoster.util.UserContext.getRole();
        Long currentUserId = com.petfoster.util.UserContext.getUserId();
        if (!com.petfoster.common.Constants.ROLE_ADMIN.equals(role) && !order.getUserId().equals(currentUserId)) {
            throw new BusinessException("无权查看此订单的日常记录");
        }
        
        return dailyRecordMapper.selectByOrderId(orderId);
    }
    
    @Override
    public PageResult<DailyRecord> getList(Long orderId, LocalDate startDate, LocalDate endDate, Long userId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<DailyRecord> list = dailyRecordMapper.selectList(orderId, startDate, endDate, userId, offset, pageSize);
        Long total = dailyRecordMapper.selectCount(orderId, startDate, endDate, userId);
        return new PageResult<>(list, total, pageNum, pageSize);
    }
}
