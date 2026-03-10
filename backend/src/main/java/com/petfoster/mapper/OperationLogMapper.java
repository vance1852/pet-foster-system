package com.petfoster.mapper;

import com.petfoster.entity.OperationLog;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface OperationLogMapper {
    
    int insert(OperationLog log);
    
    List<OperationLog> selectList(@Param("username") String username,
                                  @Param("operation") String operation,
                                  @Param("offset") Integer offset,
                                  @Param("limit") Integer limit);
    
    Long selectCount(@Param("username") String username,
                     @Param("operation") String operation);
}
