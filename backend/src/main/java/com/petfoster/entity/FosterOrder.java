package com.petfoster.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class FosterOrder {
    private Long orderId;
    private String orderNo;
    private Long petId;
    private Long userId;
    private Long roomId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String roomType;
    private String servicePackage;
    private BigDecimal totalAmount;
    private String status;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联字段
    private String petName;
    private String petType;
    private String username;
    private String userPhone;
    private String roomNumber;
    private List<OrderService> services;
    private List<DailyRecord> dailyRecords;
}
