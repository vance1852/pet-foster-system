package com.petfoster.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderCreateRequest {
    @NotNull(message = "宠物ID不能为空")
    private Long petId;
    
    @NotNull(message = "房间ID不能为空")
    private Long roomId;
    
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    
    private String servicePackage;
    private String remarks;
    private List<ServiceSelection> services;
    
    @Data
    public static class ServiceSelection {
        private Long serviceId;
        private Integer quantity = 1;
    }
}
