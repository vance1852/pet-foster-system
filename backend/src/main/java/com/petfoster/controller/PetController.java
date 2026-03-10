package com.petfoster.controller;

import com.petfoster.annotation.Log;
import com.petfoster.common.Constants;
import com.petfoster.common.PageResult;
import com.petfoster.common.Result;
import com.petfoster.entity.Pet;
import com.petfoster.service.PetService;
import com.petfoster.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pet")
public class PetController {
    
    @Autowired
    private PetService petService;
    
    @Log("添加宠物")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Pet pet) {
        Long userId = UserContext.getUserId();
        pet.setOwnerId(userId);
        petService.add(pet);
        return Result.success();
    }
    
    @Log("更新宠物")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Pet pet) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        petService.update(pet, userId, role);
        return Result.success();
    }
    
    @Log("删除宠物")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        petService.delete(id, userId, role);
        return Result.success();
    }
    
    @GetMapping("/{id}")
    public Result<Pet> getById(@PathVariable("id") Long id) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        Pet pet = petService.getById(id, userId, role);
        return Result.success(pet);
    }
    
    @GetMapping("/my")
    public Result<List<Pet>> getMyPets() {
        String role = UserContext.getRole();
        // 管理员可以看到所有宠物
        if (Constants.ROLE_ADMIN.equals(role)) {
            List<Pet> pets = petService.getAll();
            return Result.success(pets);
        }
        Long userId = UserContext.getUserId();
        List<Pet> pets = petService.getByOwnerId(userId);
        return Result.success(pets);
    }
    
    @GetMapping("/list")
    public Result<PageResult<Pet>> list(
            @RequestParam(required = false) String petName,
            @RequestParam(required = false) String petType,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        
        // 普通用户只能查看自己的宠物
        if (!Constants.ROLE_ADMIN.equals(role)) {
            ownerId = userId;
        }
        
        PageResult<Pet> result = petService.getList(petName, petType, ownerId, pageNum, pageSize);
        return Result.success(result);
    }
}
