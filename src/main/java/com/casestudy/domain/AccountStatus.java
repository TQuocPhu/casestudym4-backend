package com.casestudy.domain;

public enum AccountStatus {
    PENDING_VERIFICATION, //Chờ xác nhận
    ACTIVE,               //Đang hoạt động
    SUSPENDED,            //Tạm khóa
    DEACTIVATED,          // Người dùng tự khóa
    BANNED,               // Khóa vĩnh viễn
    CLOSED                // Tài khoản đã bị đóng
}
