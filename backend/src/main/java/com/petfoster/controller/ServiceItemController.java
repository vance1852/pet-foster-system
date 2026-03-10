package com.petfoster.controller;

import com.petfoster.annotation.Log;
import com.petfoster.annotation.RequireAdmin;
import com.petfoster.common.PageResult;
import com.petfoster.common.Result;
import com.petfoster.entity.ServiceItem;
import com.petfoster.service.ServiceItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service")
public class ServiceItemController {
    
    @Autowired
    private ServiceItemService serviceItemService;
    
    @RequireAdmin
    @Log("添加服务项目")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody ServiceItem serviceItem) {
        serviceItemService.add(serviceItem);
        return Result.success();
    }
    
    @RequireAdmin
    @Log("更新服务项目")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody ServiceItem serviceItem) {
        serviceItemService.update(serviceItem);
        return Result.success();
    }
    
    @RequireAdmin
    @Log("删除服务项目")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        serviceItemService.delete(id);
        return Result.success();
    }
    
    @GetMapping("/{id}")
    public Result<ServiceItem> getById(@PathVariable("id") Long id) {
        ServiceItem serviceItem = serviceItemService.getById(id);
        return Result.success(serviceItem);
    }
    
    @GetMapping("/all")
    public Result<List<ServiceItem>> getAll() {
        List<ServiceItem> list = serviceItemService.getAll();
        return Result.success(list);
    }
    
    @GetMapping("/available")
    public Result<List<ServiceItem>> getAvailable() {
        List<ServiceItem> list = serviceItemService.getAvailable();
        return Result.success(list);
    }
    
    @GetMapping("/list")
    public Result<PageResult<ServiceItem>> list(
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ServiceItem> result = serviceItemService.getList(serviceName, status, pageNum, pageSize);
        return Result.success(result);
    }
}
