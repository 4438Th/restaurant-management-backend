package com.hth4438.restaurant_management_backend.common.constant;

import com.hth4438.restaurant_management_backend.common.status.UserStatus;
import com.hth4438.restaurant_management_backend.entity.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToMany;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum SystemAccount {
    ADMIN("admin",
            "admin123",
            "SYSTEM ADMINISTRATOR",
            "0123456789",
            "hth.admin123@gmail.com",
            SystemAccount.parseDate("01/01/2000"))
    ;
    String username;
    String password;
    String fullName;
    String phoneNumber;
    String email;
    LocalDate dob;
    private static LocalDate parseDate(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return LocalDate.parse(dateStr, formatter);
    }
}
