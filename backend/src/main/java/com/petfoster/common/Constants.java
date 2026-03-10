package com.petfoster.common;

public class Constants {
    
    // 用户角色
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";
    
    // 用户状态
    public static final Integer STATUS_DISABLED = 0;
    public static final Integer STATUS_ENABLED = 1;
    
    // 宠物类型
    public static final String PET_TYPE_DOG = "DOG";
    public static final String PET_TYPE_CAT = "CAT";
    public static final String PET_TYPE_BIRD = "BIRD";
    public static final String PET_TYPE_OTHER = "OTHER";
    
    // 房间类型
    public static final String ROOM_TYPE_STANDARD = "STANDARD";
    public static final String ROOM_TYPE_DELUXE = "DELUXE";
    public static final String ROOM_TYPE_VIP = "VIP";
    
    // 房间状态
    public static final String ROOM_STATUS_AVAILABLE = "AVAILABLE";
    public static final String ROOM_STATUS_RESERVED = "RESERVED";
    public static final String ROOM_STATUS_OCCUPIED = "OCCUPIED";
    public static final String ROOM_STATUS_CLEANING = "CLEANING";
    
    // 订单状态
    public static final String ORDER_STATUS_PENDING = "PENDING";
    public static final String ORDER_STATUS_CONFIRMED = "CONFIRMED";
    public static final String ORDER_STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String ORDER_STATUS_COMPLETED = "COMPLETED";
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";
    
    // JWT相关
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    
    private Constants() {}
}
