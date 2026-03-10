package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.entity.ServiceItem;
import java.util.List;

public interface ServiceItemService {
    
    void add(ServiceItem serviceItem);
    
    void update(ServiceItem serviceItem);
    
    void delete(Long serviceId);
    
    ServiceItem getById(Long serviceId);
    
    List<ServiceItem> getAll();
    
    List<ServiceItem> getAvailable();
    
    PageResult<ServiceItem> getList(String serviceName, Integer status, Integer pageNum, Integer pageSize);
}
