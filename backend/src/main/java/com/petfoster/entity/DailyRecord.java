package com.petfoster.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DailyRecord {
    private Long recordId;
    private Long orderId;
    private LocalDate recordDate;
    private String diet;
    private String defecation;
    private String activity;
    private String spirit;
    private String remarks;
    private String mediaUrls;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联字段
    private String petName;
    private String orderNo;
}
