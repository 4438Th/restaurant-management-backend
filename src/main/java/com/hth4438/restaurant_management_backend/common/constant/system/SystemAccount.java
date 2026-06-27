package com.hth4438.restaurant_management_backend.common.constant.system;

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
            "admin123",
            "SYSTEM ADMINISTRATOR",
            "0123456789",
            "hth.admin123@gmail.com",
           LocalDate.of(2000,1,1))
    ;
    String username;
    String password;
    String fullName;
    String phoneNumber;
    String email;
    LocalDate dob;
}
