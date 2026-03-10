package com.petfoster.mapper;

import com.petfoster.entity.OrderService;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface OrderServiceMapper {
    
    int insert(OrderService orderService);
    
    int batchInsert(@Param("list") List<OrderService> list);
    
    int deleteByOrderId(@Param("orderId") Long orderId);
    
    List<OrderService> selectByOrderId(@Param("orderId") Long orderId);
}
