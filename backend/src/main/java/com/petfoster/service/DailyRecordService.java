package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.entity.DailyRecord;
import java.time.LocalDate;
import java.util.List;

public interface DailyRecordService {
    
    void add(DailyRecord record);
    
    void update(DailyRecord record);
    
    void delete(Long recordId);
    
    DailyRecord getById(Long recordId);
    
    List<DailyRecord> getByOrderId(Long orderId);
    
    PageResult<DailyRecord> getList(Long orderId, LocalDate startDate, LocalDate endDate, Long userId, Integer pageNum, Integer pageSize);
}
