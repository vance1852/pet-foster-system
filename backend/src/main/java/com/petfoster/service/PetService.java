package com.petfoster.service;

import com.petfoster.common.PageResult;
import com.petfoster.entity.Pet;
import java.util.List;

public interface PetService {
    
    void add(Pet pet);
    
    void update(Pet pet);
    
    void delete(Long petId);
    
    Pet getById(Long petId);
    
    List<Pet> getByOwnerId(Long ownerId);
    
    List<Pet> getAll();
    
    PageResult<Pet> getList(String petName, String petType, Long ownerId, Integer pageNum, Integer pageSize);
}
