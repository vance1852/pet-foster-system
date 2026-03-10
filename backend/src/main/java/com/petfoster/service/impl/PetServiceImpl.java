package com.petfoster.service.impl;

import com.petfoster.common.BusinessException;
import com.petfoster.common.PageResult;
import com.petfoster.entity.Pet;
import com.petfoster.mapper.FosterOrderMapper;
import com.petfoster.mapper.PetMapper;
import com.petfoster.service.PetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PetServiceImpl implements PetService {
    
    private static final Logger logger = LoggerFactory.getLogger(PetServiceImpl.class);
    
    @Autowired
    private PetMapper petMapper;
    
    @Autowired
    private FosterOrderMapper fosterOrderMapper;
    
    @Override
    @Transactional
    public void add(Pet pet) {
        petMapper.insert(pet);
        logger.info("添加宠物: petId={}, petName={}", pet.getPetId(), pet.getPetName());
    }
    
    @Override
    @Transactional
    public void update(Pet pet) {
        Pet existing = petMapper.selectById(pet.getPetId());
        if (existing == null) {
            throw new BusinessException("宠物不存在");
        }
        petMapper.update(pet);
        logger.info("更新宠物: petId={}", pet.getPetId());
    }
    
    @Override
    @Transactional
    public void delete(Long petId) {
        Pet existing = petMapper.selectById(petId);
        if (existing == null) {
            throw new BusinessException("宠物不存在");
        }
        
        // 检查是否有未完成的订单
        int activeOrders = fosterOrderMapper.countActiveOrdersByPetId(petId);
        if (activeOrders > 0) {
            throw new BusinessException("该宠物存在未完成的寄养订单，无法删除");
        }
        
        petMapper.deleteById(petId);
        logger.info("删除宠物: petId={}", petId);
    }
    
    @Override
    public Pet getById(Long petId) {
        return petMapper.selectById(petId);
    }
    
    @Override
    public List<Pet> getByOwnerId(Long ownerId) {
        return petMapper.selectByOwnerId(ownerId);
    }
    
    @Override
    public List<Pet> getAll() {
        return petMapper.selectAll();
    }
    
    @Override
    public PageResult<Pet> getList(String petName, String petType, Long ownerId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Pet> list = petMapper.selectList(petName, petType, ownerId, offset, pageSize);
        Long total = petMapper.selectCount(petName, petType, ownerId);
        return new PageResult<>(list, total, pageNum, pageSize);
    }
}
