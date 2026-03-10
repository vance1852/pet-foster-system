package com.petfoster.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Room {
    private Long roomId;
    private String roomNumber;
    private String roomType;
    private String status;
    private BigDecimal pricePerDay;
    private String description;
    private Integer capacity;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 当前活跃订单数（非数据库字段）
    private Integer currentOccupancy;
}
