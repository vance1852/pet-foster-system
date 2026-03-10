package com.petfoster.service.impl;

import com.petfoster.common.BusinessException;
import com.petfoster.common.Constants;
import com.petfoster.common.PageResult;
import com.petfoster.dto.OrderCreateRequest;
import com.petfoster.entity.*;
import com.petfoster.mapper.*;
import com.petfoster.service.FosterOrderService;
import com.petfoster.util.OrderNoGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class FosterOrderServiceImpl implements FosterOrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(FosterOrderServiceImpl.class);
    
    @Autowired
    private FosterOrderMapper fosterOrderMapper;
    @Autowired
    private OrderServiceMapper orderServiceMapper;
    @Autowired
    private PetMapper petMapper;
    @Autowired
    private RoomMapper roomMapper;
    @Autowired
    private ServiceItemMapper serviceItemMapper;
    
    @Override
    @Transactional
    public FosterOrder create(OrderCreateRequest request, Long userId) {
        // 验证宠物
        Pet pet = petMapper.selectById(request.getPetId());
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        
        // 检查宠物是否有时间冲突的订单
        int conflictOrders = fosterOrderMapper.countConflictOrdersByPetId(
            request.getPetId(), request.getStartTime(), request.getEndTime());
        if (conflictOrders > 0) {
            throw new BusinessException("该宠物在此时间段已有寄养订单");
        }
        
        // 验证房间
        Room room = roomMapper.selectById(request.getRoomId());
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        
        // 检查房间容量
        int activeOrders = fosterOrderMapper.countActiveOrdersByRoomId(room.getRoomId());
        if (activeOrders >= room.getCapacity()) {
            throw new BusinessException("房间已满，当前已有" + activeOrders + "个活跃订单，容量为" + room.getCapacity());
        }
        
        // 计算天数
        long days = ChronoUnit.DAYS.between(request.getStartTime().toLocalDate(), request.getEndTime().toLocalDate());
        if (days <= 0) {
            throw new BusinessException("结束时间必须大于开始时间");
        }
        
        // 计算房间费用
        BigDecimal roomCost = room.getPricePerDay().multiply(BigDecimal.valueOf(days));
        BigDecimal totalAmount = roomCost;
        
        // 创建订单 - 使用宠物主人作为订单客户
        FosterOrder order = new FosterOrder();
        order.setOrderNo(OrderNoGenerator.generate());
        order.setPetId(request.getPetId());
        order.setUserId(pet.getOwnerId());  // 使用宠物主人ID
        order.setRoomId(request.getRoomId());
        order.setStartTime(request.getStartTime());
        order.setEndTime(request.getEndTime());
        order.setRoomType(room.getRoomType());
        order.setServicePackage(request.getServicePackage());
        order.setStatus(Constants.ORDER_STATUS_PENDING);
        order.setRemarks(request.getRemarks());
        
        // 处理服务项目
        List<OrderService> orderServices = new ArrayList<>();
        if (request.getServices() != null && !request.getServices().isEmpty()) {
            for (OrderCreateRequest.ServiceSelection selection : request.getServices()) {
                ServiceItem serviceItem = serviceItemMapper.selectById(selection.getServiceId());
                if (serviceItem != null && serviceItem.getStatus() == 1) {
                    OrderService os = new OrderService();
                    os.setServiceId(selection.getServiceId());
                    os.setQuantity(selection.getQuantity());
                    BigDecimal subtotal = serviceItem.getPrice()
                            .multiply(BigDecimal.valueOf(selection.getQuantity()))
                            .multiply(BigDecimal.valueOf(days));
                    os.setSubtotal(subtotal);
                    orderServices.add(os);
                    totalAmount = totalAmount.add(subtotal);
                }
            }
        }
        
        order.setTotalAmount(totalAmount);
        fosterOrderMapper.insert(order);
        
        // 保存订单服务关联
        if (!orderServices.isEmpty()) {
            for (OrderService os : orderServices) {
                os.setOrderId(order.getOrderId());
            }
            orderServiceMapper.batchInsert(orderServices);
        }
        
        // 更新房间状态（根据活跃订单数和容量）
        updateRoomStatus(room.getRoomId());
        
        logger.info("创建寄养订单: orderId={}, orderNo={}", order.getOrderId(), order.getOrderNo());
        return order;
    }
    
    /**
     * 根据房间当前订单情况更新房间状态
     */
    private void updateRoomStatus(Long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) return;
        
        int activeOrders = fosterOrderMapper.countActiveOrdersByRoomId(roomId);
        int inProgressOrders = fosterOrderMapper.countInProgressOrdersByRoomId(roomId);
        
        String newStatus;
        if (activeOrders == 0) {
            newStatus = Constants.ROOM_STATUS_AVAILABLE;
        } else if (inProgressOrders > 0) {
            newStatus = Constants.ROOM_STATUS_OCCUPIED;
        } else {
            newStatus = Constants.ROOM_STATUS_RESERVED;
        }
        
        if (!newStatus.equals(room.getStatus())) {
            roomMapper.updateStatus(roomId, newStatus);
            logger.info("更新房间状态: roomId={}, status={}", roomId, newStatus);
        }
    }
    
    @Override
    @Transactional
    public void update(FosterOrder order) {
        FosterOrder existing = fosterOrderMapper.selectById(order.getOrderId());
        if (existing == null) {
            throw new BusinessException("订单不存在");
        }
        fosterOrderMapper.update(order);
        logger.info("更新订单: orderId={}", order.getOrderId());
    }
    
    @Override
    @Transactional
    public void updateStatus(Long orderId, String status) {
        FosterOrder order = fosterOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        fosterOrderMapper.updateStatus(orderId, status);
        
        // 根据订单变化更新房间状态
        if (order.getRoomId() != null) {
            updateRoomStatus(order.getRoomId());
        }
        
        logger.info("更新订单状态: orderId={}, status={}", orderId, status);
    }
    
    @Override
    @Transactional
    public void cancel(Long orderId, Long userId) {
        FosterOrder order = fosterOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!Constants.ORDER_STATUS_PENDING.equals(order.getStatus())) {
            throw new BusinessException("只能取消待确认的订单");
        }
        
        fosterOrderMapper.updateStatus(orderId, Constants.ORDER_STATUS_CANCELLED);
        
        // 更新房间状态
        if (order.getRoomId() != null) {
            updateRoomStatus(order.getRoomId());
        }
        
        logger.info("取消订单: orderId={}", orderId);
    }
    
    @Override
    public FosterOrder getById(Long orderId) {
        FosterOrder order = fosterOrderMapper.selectById(orderId);
        if (order != null) {
            // 权限校验：管理员可以查看任意订单，普通用户只能查看自己的订单
            String role = com.petfoster.util.UserContext.getRole();
            Long currentUserId = com.petfoster.util.UserContext.getUserId();
            if (!com.petfoster.common.Constants.ROLE_ADMIN.equals(role) && !order.getUserId().equals(currentUserId)) {
                throw new BusinessException("无权查看此订单");
            }
            order.setServices(orderServiceMapper.selectByOrderId(orderId));
        }
        return order;
    }
    
    @Override
    public FosterOrder getByOrderNo(String orderNo) {
        FosterOrder order = fosterOrderMapper.selectByOrderNo(orderNo);
        if (order != null) {
            // 权限校验：管理员可以查看任意订单，普通用户只能查看自己的订单
            String role = com.petfoster.util.UserContext.getRole();
            Long currentUserId = com.petfoster.util.UserContext.getUserId();
            if (!com.petfoster.common.Constants.ROLE_ADMIN.equals(role) && !order.getUserId().equals(currentUserId)) {
                throw new BusinessException("无权查看此订单");
            }
        }
        return order;
    }
    
    @Override
    public PageResult<FosterOrder> getList(String orderNo, String petName, String username, String status, Long userId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<FosterOrder> list = fosterOrderMapper.selectList(orderNo, petName, username, status, userId, offset, pageSize);
        Long total = fosterOrderMapper.selectCount(orderNo, petName, username, status, userId);
        return new PageResult<>(list, total, pageNum, pageSize);
    }
    
    @Override
    public Map<String, Object> getStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", fosterOrderMapper.countAll(userId));
        stats.put("pendingOrders", fosterOrderMapper.countByStatus(Constants.ORDER_STATUS_PENDING, userId));
        stats.put("inProgressOrders", fosterOrderMapper.countByStatus(Constants.ORDER_STATUS_IN_PROGRESS, userId));
        stats.put("completedOrders", fosterOrderMapper.countByStatus(Constants.ORDER_STATUS_COMPLETED, userId));
        return stats;
    }
}
