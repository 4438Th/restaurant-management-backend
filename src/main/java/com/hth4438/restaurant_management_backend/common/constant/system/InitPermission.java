package com.hth4438.restaurant_management_backend.common.constant.system;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum InitPermission {
    CREATE_USER("CREATE_USER", "Quyền tạo tài khoản nhân viên mới"),
    UPDATE_USER("UPDATE_USER", "Quyền cập nhật thông tin nhân viên"),
    VIEW_USER("VIEW_USER", "Quyền xem thông tin chi tiết nhân viên"),
    DELETE_USER("DELETE_USER", "Quyền tạm dừng hoạt động nhân viên"),
    MANAGE_ROLES("MANAGE_ROLES", "Quyền quản lý vai trò và phân quyền hệ thống"),
    CREATE_ORDER("CREATE_ORDER", "Quyền tạo và gọi món tại bàn"),
    MANAGE_MENU("MANAGE_MENU", "Quyền quản lý món ăn, đồ uống và danh mục");

    String name;
    String description;
}
