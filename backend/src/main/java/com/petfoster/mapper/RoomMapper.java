package com.petfoster.mapper;

import com.petfoster.entity.Room;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface RoomMapper {
    
    int insert(Room room);
    
    int update(Room room);
    
    int deleteById(@Param("roomId") Long roomId);
    
    Room selectById(@Param("roomId") Long roomId);
    
    Room selectByRoomNumber(@Param("roomNumber") String roomNumber);
    
    List<Room> selectAvailable(@Param("roomType") String roomType);
    
    List<Room> selectList(@Param("roomNumber") String roomNumber,
                          @Param("roomType") String roomType,
                          @Param("status") String status,
                          @Param("offset") Integer offset,
                          @Param("limit") Integer limit);
    
    Long selectCount(@Param("roomNumber") String roomNumber,
                     @Param("roomType") String roomType,
                     @Param("status") String status);
    
    int updateStatus(@Param("roomId") Long roomId, @Param("status") String status);
    
    // 查询所有房间及其当前占用数
    List<Room> selectAllWithOccupancy();
}
