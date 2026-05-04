package com.conveniencestore.constant;

public enum PermissionAction {

    /* ================= CRUD ================= */
    VIEW("Xem"),
    CREATE("Thêm"),
    UPDATE("Sửa"),
    DELETE("Xóa"),
    RESTORE("Khôi phục"),

    /* ================= DATA ================= */
    IMPORT("Nhập dữ liệu"),
    EXPORT("Xuất dữ liệu"),
    PRINT("In ấn"),

    /* ================= BUSINESS ================= */
    APPROVE("Phê duyệt"),
    CONFIRM("Xác nhận"),
    CANCEL("Hủy"),

    /* ================= ACCOUNT ================= */
    RESET_PASSWORD("Cấp mật khẩu mới"),
    LOCK("Khóa tài khoản"),
    UNLOCK("Mở khóa tài khoản"),

    /* ================= SYSTEM ================= */
    ASSIGN("Phân quyền"),
    CONFIG("Cấu hình hệ thống"),
    STATISTIC("Xem thống kê");

    private final String displayName;

    PermissionAction(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}