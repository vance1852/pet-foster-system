package com.petfoster.mapper;

import com.petfoster.entity.ServiceItem;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ServiceItemMapper {
    
    int insert(ServiceItem serviceItem);
    
    int update(ServiceItem serviceItem);
    
    int deleteById(@Param("serviceId") Long serviceId);
    
    ServiceItem selectById(@Param("serviceId") Long serviceId);
    
    List<ServiceItem> selectAll();
    
    List<ServiceItem> selectAvailable();
    
    List<ServiceItem> selectList(@Param("serviceName") String serviceName,
                                 @Param("status") Integer status,
                                 @Param("offset") Integer offset,
                                 @Param("limit") Integer limit);
    
    Long selectCount(@Param("serviceName") String serviceName,
                     @Param("status") Integer status);
}
