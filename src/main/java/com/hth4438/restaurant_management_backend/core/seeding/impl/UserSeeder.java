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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserSeeder implements Seeder {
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
        log.info("[UserSeeder] Khởi tạo dữ liệu tài khoản hệ thống...");
        try {
            seedSuperAdmin();
            seedDemoStaffs();
            log.info("[UserSeeder] Hoàn tất khởi tạo dữ liệu tài khoản!");
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khởi tạo dữ liệu tài khoản", e);
        }
    }

    private void seedSuperAdmin() {
        var adminAccount = SystemAccount.ADMIN;
        if (!userRepository.existsByUsername(adminAccount.getUsername())) {
            Role adminRole = roleRepository.findById(adminAccount.getRoleName())
                    .orElseThrow(() -> new IllegalStateException("Role ADMIN chưa được khởi tạo bởi SecuritySeeder"));
            User admin = new User();
            admin.setUsername(adminAccount.getUsername());
            admin.setPassword(passwordEncoder.encode(adminAccount.getPassword()));
            admin.setFullName(adminAccount.getFullName());
            admin.setEmail(adminAccount.getEmail());
            admin.setPhoneNumber(adminAccount.getPhoneNumber());
            admin.setRoles(Set.of(adminRole));
            admin.setStatus(UserStatus.ACTIVE);
            userRepository.save(admin);
            log.info("CREDENTIALS: Username: '{}' | Password: '{}'", adminAccount.getUsername(), adminAccount.getPassword());
        }
    }

    private void seedDemoStaffs() {
        var managerAccount = SystemAccount.MANAGER;
        if (!userRepository.existsByUsername(managerAccount.getUsername())) {
            Role managerRole = roleRepository.findById(managerAccount.getRoleName())
                    .orElseThrow(() -> new IllegalStateException("Role MANAGER chưa được khởi tạo bởi SecuritySeeder"));
            User manager = new User();
            manager.setUsername(managerAccount.getUsername());
            manager.setPassword(passwordEncoder.encode(managerAccount.getPassword()));
            manager.setFullName(managerAccount.getFullName());
            manager.setEmail(managerAccount.getEmail());
            manager.setPhoneNumber(managerAccount.getPhoneNumber());
            manager.setRoles(Set.of(managerRole));
            manager.setStatus(UserStatus.ACTIVE);
            userRepository.save(manager);
            log.info("CREDENTIALS: Username: '{}' | Password: '{}'", managerAccount.getUsername(), managerAccount.getPassword());
        }
        var waiterAccount = SystemAccount.WAITER;
        if (!userRepository.existsByUsername(waiterAccount.getUsername())) {
            Role waiterRole = roleRepository.findById(waiterAccount.getRoleName())
                    .orElseThrow(() -> new IllegalStateException("Role WAITER chưa được khởi tạo bởi SecuritySeeder"));
            User waiter = new User();
            waiter.setUsername(waiterAccount.getUsername());
            waiter.setPassword(passwordEncoder.encode(waiterAccount.getPassword()));
            waiter.setFullName(waiterAccount.getFullName());
            waiter.setEmail(waiterAccount.getEmail());
            waiter.setPhoneNumber(waiterAccount.getPhoneNumber());
            waiter.setRoles(Set.of(waiterRole));
            waiter.setStatus(UserStatus.ACTIVE);
            userRepository.save(waiter);
            log.info("CREDENTIALS: Username: '{}' | Password: '{}'", waiterAccount.getUsername(), waiterAccount.getPassword());
        }
    }
}
