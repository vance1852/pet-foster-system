package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.entity.Pet;
import java.util.List;

public interface PetService {
    
    void add(Pet pet);
    
    void update(Pet pet, Long userId, String role);
    
    void delete(Long petId, Long userId, String role);
    
    Pet getById(Long petId, Long userId, String role);
    
    List<Pet> getByOwnerId(Long ownerId);
    
    List<Pet> getAll();
    
    PageResult<Pet> getList(String petName, String petType, Long ownerId, Integer pageNum, Integer pageSize);
}
