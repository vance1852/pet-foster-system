package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.entity.DailyRecord;
import java.time.LocalDate;
import java.util.List;

public interface DailyRecordService {
    
    void add(DailyRecord record, Long userId, String role);
    
    void update(DailyRecord record, Long userId, String role);
    
    void delete(Long recordId, Long userId, String role);
    
    DailyRecord getById(Long recordId, Long userId, String role);
    
    List<DailyRecord> getByOrderId(Long orderId, Long userId, String role);
    
    PageResult<DailyRecord> getList(Long orderId, LocalDate startDate, LocalDate endDate, Long userId, Integer pageNum, Integer pageSize);
}
