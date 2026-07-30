package com.hth4438.restaurant_management_backend.core.seeding.impl;

import com.hth4438.restaurant_management_backend.common.constant.business.UserStatus;
import com.hth4438.restaurant_management_backend.core.seeding.Seeder;
import com.hth4438.restaurant_management_backend.core.seeding.preset.SystemAccount;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import com.hth4438.restaurant_management_backend.modules.identity.repository.RoleRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile({"prod", "dev"})
public class AdminSeeder implements Seeder {
    UserRepository userRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;

    @Override
    public int getOrder() {
        return 2;
    }

    @Override
    @Transactional
    public void seed() {
        log.info("[AdminSeeder] Khởi tạo dữ liệu tài khoản ADMIN...");
        try {
            SystemAccount account = SystemAccount.ADMIN;

            if (userRepository.existsByUsername(account.getUsername())
                    || userRepository.existsByEmail(account.getEmail())
                    || userRepository.existsByPhoneNumber(account.getPhoneNumber())) {
                log.info("=> Tài khoản ADMIN đã tồn tại sẵn.");
                return;
            }

            Role role = roleRepository.findById(account.getRoleName())
                    .orElseThrow(() -> new IllegalStateException("Thất bại: Role " + account.getRoleName() + " chưa được định danh!"));

            User admin = new User();
            admin.setUsername(account.getUsername());
            admin.setPassword(passwordEncoder.encode(account.getPassword()));
            admin.setFullName(account.getFullName());
            admin.setEmail(account.getEmail());
            admin.setPhoneNumber(account.getPhoneNumber());
            admin.setDob(account.getDob());
            admin.setRoles(Set.of(role));
            admin.setStatus(UserStatus.ACTIVE);

            userRepository.save(admin);
            log.info("[AdminSeeder] Khởi tạo thành công tài khoản ADMIN: '{}'", account.getUsername());
        } catch (Exception e) {
            throw new RuntimeException("[AdminSeeder] Lỗi khởi tạo dữ liệu!", e);
        }
    }
}
