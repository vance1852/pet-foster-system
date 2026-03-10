package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.entity.Room;
import java.util.List;

public interface RoomService {
    
    void add(Room room);
    
    void update(Room room);
    
    void delete(Long roomId);
    
    Room getById(Long roomId);
    
    List<Room> getAvailable(String roomType);
    
    List<Room> getAvailableWithCapacity(String roomType);
    
    PageResult<Room> getList(String roomNumber, String roomType, String status, Integer pageNum, Integer pageSize);
    
    void updateStatus(Long roomId, String status);
}
