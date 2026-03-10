package com.petfoster.mapper;

import com.petfoster.entity.DailyRecord;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;

public interface DailyRecordMapper {
    
    int insert(DailyRecord record);
    
    int update(DailyRecord record);
    
    int deleteById(@Param("recordId") Long recordId);
    
    DailyRecord selectById(@Param("recordId") Long recordId);
    
    List<DailyRecord> selectByOrderId(@Param("orderId") Long orderId);
    
    DailyRecord selectByOrderIdAndDate(@Param("orderId") Long orderId, @Param("recordDate") LocalDate recordDate);
    
    List<DailyRecord> selectList(@Param("orderId") Long orderId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate,
                                 @Param("userId") Long userId,
                                 @Param("offset") Integer offset,
                                 @Param("limit") Integer limit);
    
    Long selectCount(@Param("orderId") Long orderId,
                     @Param("startDate") LocalDate startDate,
                     @Param("endDate") LocalDate endDate,
                     @Param("userId") Long userId);
}
