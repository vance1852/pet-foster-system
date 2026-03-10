package com.petfoster.controller;

import com.petfoster.annotation.Log;
import com.petfoster.annotation.RequireAdmin;
import com.petfoster.common.Constants;
import com.petfoster.common.PageResult;
import com.petfoster.common.Result;
import com.petfoster.dto.OrderCreateRequest;
import com.petfoster.entity.FosterOrder;
import com.petfoster.service.FosterOrderService;
import com.petfoster.util.UserContext;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class FosterOrderController {
    
    @Autowired
    private FosterOrderService fosterOrderService;
    
    @Log("创建寄养订单")
    @PostMapping("/create")
    public Result<FosterOrder> create(@Valid @RequestBody OrderCreateRequest request) {
        Long userId = UserContext.getUserId();
        FosterOrder order = fosterOrderService.create(request, userId);
        return Result.success("订单创建成功", order);
    }
    
    @RequireAdmin
    @Log("更新订单")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody FosterOrder order) {
        fosterOrderService.update(order);
        return Result.success();
    }
    
    @RequireAdmin
    @Log("更新订单状态")
    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestParam Long orderId, @RequestParam String status) {
        fosterOrderService.updateStatus(orderId, status);
        return Result.success();
    }
    
    @Log("取消订单")
    @DeleteMapping("/{id}")
    public Result<Void> cancel(@PathVariable("id") Long id) {
        Long userId = UserContext.getUserId();
        fosterOrderService.cancel(id, userId);
        return Result.success();
    }
    
    @GetMapping("/{id}")
    public Result<FosterOrder> getById(@PathVariable("id") Long id) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        FosterOrder order = fosterOrderService.getById(id, userId, role);
        return Result.success(order);
    }
    
    @GetMapping("/no/{orderNo}")
    public Result<FosterOrder> getByOrderNo(@PathVariable("orderNo") String orderNo) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        FosterOrder order = fosterOrderService.getByOrderNo(orderNo, userId, role);
        return Result.success(order);
    }
    
    @GetMapping("/my")
    public Result<PageResult<FosterOrder>> getMyOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        PageResult<FosterOrder> result = fosterOrderService.getList(null, null, null, status, userId, pageNum, pageSize);
        return Result.success(result);
    }
    
    @GetMapping("/list")
    public Result<PageResult<FosterOrder>> list(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String petName,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        String role = UserContext.getRole();
        Long userId = null;
        
        // 普通用户只能查看自己的订单
        if (!Constants.ROLE_ADMIN.equals(role)) {
            userId = UserContext.getUserId();
        }
        
        PageResult<FosterOrder> result = fosterOrderService.getList(orderNo, petName, username, status, userId, pageNum, pageSize);
        return Result.success(result);
    }
    
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        String role = UserContext.getRole();
        Long userId = null;
        
        // 普通用户只能查看自己的订单统计
        if (!Constants.ROLE_ADMIN.equals(role)) {
            userId = UserContext.getUserId();
        }
        
        Map<String, Object> stats = fosterOrderService.getStatistics(userId);
        return Result.success(stats);
    }
}
