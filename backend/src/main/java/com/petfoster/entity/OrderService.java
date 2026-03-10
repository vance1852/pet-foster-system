package com.petfoster.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderService {
    private Long id;
    private Long orderId;
    private Long serviceId;
    private Integer quantity;
    private BigDecimal subtotal;
    private LocalDateTime createTime;
    
    // 关联字段
    private String serviceName;
    private BigDecimal servicePrice;
}
