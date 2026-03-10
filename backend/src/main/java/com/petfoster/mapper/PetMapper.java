package com.petfoster.mapper;

import com.petfoster.entity.Pet;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface PetMapper {
    
    int insert(Pet pet);
    
    int update(Pet pet);
    
    int deleteById(@Param("petId") Long petId);
    
    Pet selectById(@Param("petId") Long petId);
    
    List<Pet> selectByOwnerId(@Param("ownerId") Long ownerId);
    
    List<Pet> selectList(@Param("petName") String petName,
                         @Param("petType") String petType,
                         @Param("ownerId") Long ownerId,
                         @Param("offset") Integer offset,
                         @Param("limit") Integer limit);
    
    Long selectCount(@Param("petName") String petName,
                     @Param("petType") String petType,
                     @Param("ownerId") Long ownerId);
    
    List<Pet> selectAll();
}
