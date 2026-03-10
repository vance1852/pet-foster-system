package com.petfoster.controller;

import com.petfoster.annotation.Log;
import com.petfoster.annotation.RequireAdmin;
import com.petfoster.common.PageResult;
import com.petfoster.common.Result;
import com.petfoster.entity.Room;
import com.petfoster.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room")
public class RoomController {
    
    @Autowired
    private RoomService roomService;
    
    @RequireAdmin
    @Log("添加房间")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Room room) {
        roomService.add(room);
        return Result.success();
    }
    
    @RequireAdmin
    @Log("更新房间")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Room room) {
        roomService.update(room);
        return Result.success();
    }
    
    @RequireAdmin
    @Log("删除房间")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        roomService.delete(id);
        return Result.success();
    }
    
    @GetMapping("/{id}")
    public Result<Room> getById(@PathVariable("id") Long id) {
        Room room = roomService.getById(id);
        return Result.success(room);
    }
    
    @GetMapping("/available")
    public Result<List<Room>> getAvailable(@RequestParam(required = false) String roomType) {
        List<Room> rooms = roomService.getAvailableWithCapacity(roomType);
        return Result.success(rooms);
    }
    
    @GetMapping("/list")
    public Result<PageResult<Room>> list(
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) String roomType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Room> result = roomService.getList(roomNumber, roomType, status, pageNum, pageSize);
        return Result.success(result);
    }
    
    @RequireAdmin
    @Log("更新房间状态")
    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestParam Long roomId, @RequestParam String status) {
        roomService.updateStatus(roomId, status);
        return Result.success();
    }
}
