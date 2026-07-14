package com.hth4438.restaurant_management_backend.core.seeding.preset;

import lombok.experimental.UtilityClass;

import java.util.List;

import static com.hth4438.restaurant_management_backend.core.seeding.preset.PermissionPreset.*;

@UtilityClass
public class RoleMatrixPreset {
    public record RolePreset(String name, String description, List<String> permissions) {
    }

    public List<RolePreset> ROLES = List.of(
            new RolePreset("ADMIN", "Toàn quyền hệ thống ", List.of()),

            new RolePreset("MANAGER", "Quản lý nhà hàng", List.of(
                    MENU_CATEGORY_VIEW, MENU_CATEGORY_CREATE, MENU_CATEGORY_UPDATE, MENU_CATEGORY_DELETE,
                    DISH_VIEW, DISH_CREATE, DISH_UPDATE, DISH_DELETE,
                    TABLE_VIEW, TABLE_CREATE, TABLE_UPDATE, TABLE_DELETE,
                    RESERVATION_VIEW, RESERVATION_CREATE, RESERVATION_UPDATE, RESERVATION_CANCEL,
                    ORDER_VIEW, ORDER_CREATE, ORDER_UPDATE, ORDER_CANCEL,
                    INVOICE_VIEW, INVOICE_CREATE, INVOICE_UPDATE, INVOICE_DISCOUNT, INVOICE_REFUND,
                    KITCHEN_VIEW, KITCHEN_UPDATE,
                    USER_VIEW
            )),

            new RolePreset("WAITER", "Nhân viên phục vụ", List.of(
                    RESERVATION_VIEW, RESERVATION_CREATE, RESERVATION_UPDATE, RESERVATION_CANCEL,
                    ORDER_VIEW, ORDER_CREATE, ORDER_UPDATE, ORDER_CANCEL,
                    TABLE_VIEW,
                    MENU_CATEGORY_VIEW,
                    DISH_VIEW
            )),

            new RolePreset("CASHIER", "Nhân viên thu ngân", List.of(
                    RESERVATION_VIEW, RESERVATION_CREATE, RESERVATION_UPDATE, RESERVATION_CANCEL,
                    ORDER_VIEW, ORDER_CREATE, ORDER_UPDATE, ORDER_CANCEL,
                    TABLE_VIEW,
                    MENU_CATEGORY_VIEW,
                    DISH_VIEW,
                    INVOICE_VIEW, INVOICE_CREATE, INVOICE_UPDATE, INVOICE_DISCOUNT
            )),

            new RolePreset("CHEF", "Khu vực bếp", List.of(
                    KITCHEN_VIEW, KITCHEN_UPDATE,
                    DISH_VIEW, DISH_UPDATE
            )),

            new RolePreset("BAR", "Khu vực pha chế", List.of(
                    KITCHEN_VIEW, KITCHEN_UPDATE,
                    DISH_VIEW, DISH_UPDATE
            ))
    );
}
