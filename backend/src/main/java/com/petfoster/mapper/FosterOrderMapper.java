package com.petfoster.mapper;

import com.petfoster.entity.FosterOrder;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface FosterOrderMapper {
    
    int insert(FosterOrder order);
    
    int update(FosterOrder order);
    
    int deleteById(@Param("orderId") Long orderId);
    
    FosterOrder selectById(@Param("orderId") Long orderId);
    
    FosterOrder selectByOrderNo(@Param("orderNo") String orderNo);
    
    List<FosterOrder> selectByUserId(@Param("userId") Long userId);
    
    List<FosterOrder> selectList(@Param("orderNo") String orderNo,
                                 @Param("petName") String petName,
                                 @Param("username") String username,
                                 @Param("status") String status,
                                 @Param("userId") Long userId,
                                 @Param("offset") Integer offset,
                                 @Param("limit") Integer limit);
    
    Long selectCount(@Param("orderNo") String orderNo,
                     @Param("petName") String petName,
                     @Param("username") String username,
                     @Param("status") String status,
                     @Param("userId") Long userId);
    
    int updateStatus(@Param("orderId") Long orderId, @Param("status") String status);
    
    // 统计相关
    Long countByStatus(@Param("status") String status, @Param("userId") Long userId);
    
    Long countAll(@Param("userId") Long userId);
    
    // 查询房间当前活跃订单数（PENDING, CONFIRMED, IN_PROGRESS状态）
    int countActiveOrdersByRoomId(@Param("roomId") Long roomId);
    
    // 查询房间当前进行中订单数（IN_PROGRESS状态）
    int countInProgressOrdersByRoomId(@Param("roomId") Long roomId);
    
    // 查询宠物在指定时间段是否有冲突订单
    int countConflictOrdersByPetId(@Param("petId") Long petId, 
                                   @Param("startTime") java.time.LocalDateTime startTime,
                                   @Param("endTime") java.time.LocalDateTime endTime);
    
    // 查询宠物未完成的订单数（PENDING, CONFIRMED, IN_PROGRESS状态）
    int countActiveOrdersByPetId(@Param("petId") Long petId);
}
