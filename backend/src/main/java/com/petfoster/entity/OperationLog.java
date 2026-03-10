package com.petfoster.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationLog {
    private Long logId;
    private Long userId;
    private String username;
    private String operation;
    private String method;
    private String params;
    private String ip;
    private Integer result;
    private String errorMsg;
    private Long costTime;
    private LocalDateTime createTime;
}
