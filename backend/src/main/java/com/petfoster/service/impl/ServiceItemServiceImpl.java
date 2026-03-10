package com.petfoster.service.impl;

import com.petfoster.common.BusinessException;
import com.petfoster.common.PageResult;
import com.petfoster.entity.ServiceItem;
import com.petfoster.mapper.ServiceItemMapper;
import com.petfoster.service.ServiceItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceItemServiceImpl implements ServiceItemService {
    
    private static final Logger logger = LoggerFactory.getLogger(ServiceItemServiceImpl.class);
    
    @Autowired
    private ServiceItemMapper serviceItemMapper;
    
    @Override
    @Transactional
    public void add(ServiceItem serviceItem) {
        serviceItemMapper.insert(serviceItem);
        logger.info("添加服务项目: serviceId={}, serviceName={}", serviceItem.getServiceId(), serviceItem.getServiceName());
    }
    
    @Override
    @Transactional
    public void update(ServiceItem serviceItem) {
        ServiceItem existing = serviceItemMapper.selectById(serviceItem.getServiceId());
        if (existing == null) {
            throw new BusinessException("服务项目不存在");
        }
        serviceItemMapper.update(serviceItem);
        logger.info("更新服务项目: serviceId={}", serviceItem.getServiceId());
    }
    
    @Override
    @Transactional
    public void delete(Long serviceId) {
        ServiceItem existing = serviceItemMapper.selectById(serviceId);
        if (existing == null) {
            throw new BusinessException("服务项目不存在");
        }
        serviceItemMapper.deleteById(serviceId);
        logger.info("删除服务项目: serviceId={}", serviceId);
    }
    
    @Override
    public ServiceItem getById(Long serviceId) {
        return serviceItemMapper.selectById(serviceId);
    }
    
    @Override
    public List<ServiceItem> getAll() {
        return serviceItemMapper.selectAll();
    }
    
    @Override
    public List<ServiceItem> getAvailable() {
        return serviceItemMapper.selectAvailable();
    }
    
    @Override
    public PageResult<ServiceItem> getList(String serviceName, Integer status, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<ServiceItem> list = serviceItemMapper.selectList(serviceName, status, offset, pageSize);
        Long total = serviceItemMapper.selectCount(serviceName, status);
        return new PageResult<>(list, total, pageNum, pageSize);
    }
}
