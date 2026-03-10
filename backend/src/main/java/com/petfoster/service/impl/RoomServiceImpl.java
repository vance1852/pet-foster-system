package com.petfoster.service.impl;

import com.petfoster.common.BusinessException;
import com.petfoster.common.PageResult;
import com.petfoster.entity.Room;
import com.petfoster.mapper.FosterOrderMapper;
import com.petfoster.mapper.RoomMapper;
import com.petfoster.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {
    
    private static final Logger logger = LoggerFactory.getLogger(RoomServiceImpl.class);
    
    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private FosterOrderMapper fosterOrderMapper;
    
    @Override
    @Transactional
    public void add(Room room) {
        Room existing = roomMapper.selectByRoomNumber(room.getRoomNumber());
        if (existing != null) {
            throw new BusinessException("房间号已存在");
        }
        roomMapper.insert(room);
        logger.info("添加房间: roomId={}, roomNumber={}", room.getRoomId(), room.getRoomNumber());
    }
    
    @Override
    @Transactional
    public void update(Room room) {
        Room existing = roomMapper.selectById(room.getRoomId());
        if (existing == null) {
            throw new BusinessException("房间不存在");
        }
        roomMapper.update(room);
        logger.info("更新房间: roomId={}", room.getRoomId());
    }
    
    @Override
    @Transactional
    public void delete(Long roomId) {
        Room existing = roomMapper.selectById(roomId);
        if (existing == null) {
            throw new BusinessException("房间不存在");
        }
        
        // 检查是否有未完成的订单
        int activeOrders = fosterOrderMapper.countActiveOrdersByRoomId(roomId);
        if (activeOrders > 0) {
            throw new BusinessException("该房间存在未完成的寄养订单，无法删除");
        }
        
        roomMapper.deleteById(roomId);
        logger.info("删除房间: roomId={}", roomId);
    }
    
    @Override
    public Room getById(Long roomId) {
        return roomMapper.selectById(roomId);
    }
    
    @Override
    public List<Room> getAvailable(String roomType) {
        return roomMapper.selectAvailable(roomType);
    }
    
    @Override
    public List<Room> getAvailableWithCapacity(String roomType) {
        List<Room> allRooms = roomMapper.selectAllWithOccupancy();
        // 过滤出有剩余容量的房间
        return allRooms.stream()
                .filter(r -> {
                    int occupancy = r.getCurrentOccupancy() != null ? r.getCurrentOccupancy() : 0;
                    return occupancy < r.getCapacity();
                })
                .filter(r -> roomType == null || roomType.isEmpty() || roomType.equals(r.getRoomType()))
                .collect(java.util.stream.Collectors.toList());
    }
    
    @Override
    public PageResult<Room> getList(String roomNumber, String roomType, String status, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Room> list = roomMapper.selectList(roomNumber, roomType, status, offset, pageSize);
        Long total = roomMapper.selectCount(roomNumber, roomType, status);
        return new PageResult<>(list, total, pageNum, pageSize);
    }
    
    @Override
    @Transactional
    public void updateStatus(Long roomId, String status) {
        // 检查是否有活跃订单
        int activeOrders = fosterOrderMapper.countActiveOrdersByRoomId(roomId);
        if (activeOrders > 0) {
            throw new BusinessException("该房间有" + activeOrders + "个未结束的订单，无法手动更改状态");
        }
        roomMapper.updateStatus(roomId, status);
        logger.info("更新房间状态: roomId={}, status={}", roomId, status);
    }
}
