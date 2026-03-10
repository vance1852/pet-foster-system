package com.petfoster.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Pet {
    private Long petId;
    private String petName;
    private String petType;
    private String breed;
    private Integer age;
    private BigDecimal weight;
    private String healthStatus;
    private String specialRequirements;
    private String avatar;
    private Long ownerId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联字段
    private String ownerName;
    private String ownerPhone;
}
