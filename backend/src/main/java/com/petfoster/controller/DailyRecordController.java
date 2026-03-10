package com.petfoster.controller;

import com.petfoster.annotation.Log;
import com.petfoster.common.Constants;
import com.petfoster.common.PageResult;
import com.petfoster.common.Result;
import com.petfoster.entity.DailyRecord;
import com.petfoster.service.DailyRecordService;
import com.petfoster.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/record")
public class DailyRecordController {
    
    @Autowired
    private DailyRecordService dailyRecordService;
    
    @Log("添加日常记录")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody DailyRecord record) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        dailyRecordService.add(record, userId, role);
        return Result.success();
    }
    
    @Log("更新日常记录")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody DailyRecord record) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        dailyRecordService.update(record, userId, role);
        return Result.success();
    }
    
    @Log("删除日常记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        dailyRecordService.delete(id, userId, role);
        return Result.success();
    }
    
    @GetMapping("/{id}")
    public Result<DailyRecord> getById(@PathVariable("id") Long id) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        DailyRecord record = dailyRecordService.getById(id, userId, role);
        return Result.success(record);
    }
    
    @GetMapping("/order/{orderId}")
    public Result<List<DailyRecord>> getByOrderId(@PathVariable("orderId") Long orderId) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        List<DailyRecord> records = dailyRecordService.getByOrderId(orderId, userId, role);
        return Result.success(records);
    }
    
    @GetMapping("/list")
    public Result<PageResult<DailyRecord>> list(
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        String role = UserContext.getRole();
        Long userId = null;
        // 普通用户只能看自己宠物的记录
        if (!Constants.ROLE_ADMIN.equals(role)) {
            userId = UserContext.getUserId();
        }
        
        PageResult<DailyRecord> result = dailyRecordService.getList(orderId, startDate, endDate, userId, pageNum, pageSize);
        return Result.success(result);
    }
}
