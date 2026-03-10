package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.dto.OrderCreateRequest;
import com.petfoster.entity.FosterOrder;
import java.util.Map;

public interface FosterOrderService {
    
    FosterOrder create(OrderCreateRequest request, Long userId);
    
    void update(FosterOrder order);
    
    void updateStatus(Long orderId, String status);
    
    void cancel(Long orderId, Long userId);
    
    FosterOrder getById(Long orderId, Long userId, String role);
    
    FosterOrder getByOrderNo(String orderNo, Long userId, String role);
    
    PageResult<FosterOrder> getList(String orderNo, String petName, String username, String status, Long userId, Integer pageNum, Integer pageSize);
    
    Map<String, Object> getStatistics(Long userId);
}
