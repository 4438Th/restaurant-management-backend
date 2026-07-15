package com.hth4438.restaurant_management_backend.core.seeding.preset;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum SystemAccount {

    ADMIN("admin",
            "admin@1",
            "SYSTEM ADMINISTRATOR",
            "0123456789",
            "hth.admin123@gmail.com",
            LocalDate.of(2000, 1, 1),
            "ADMIN"),

    MANAGER("manager",
            "manager@1",
            "Nguyễn Quản Lý",
            "0987654321",
            "manager@hth4438.com",
            LocalDate.of(1999, 2, 2),
            "MANAGER"),

    WAITER("waiter",
            "waiter@1",
            "Trần Phục Vụ",
            "0135792468",
            "waiter@hth4438.com",
            LocalDate.of(1998, 3, 3),
            "WAITER"),

    CHEF("chef",
            "chef@1",
            "Lê Bếp",
            "0246813579",
            "chef@hth4438.com",
            LocalDate.of(1997, 4, 4),
            "CHEF"),

    BAR("bar",
            "bar@1",
            "Lý Bar",
            "0975318642",
            "bar@hth4438.com",
            LocalDate.of(1996, 5, 5),
            "BAR");

    String username;
    String password;
    String fullName;
    String phoneNumber;
    String email;
    LocalDate dob;
    String roleName;
}
