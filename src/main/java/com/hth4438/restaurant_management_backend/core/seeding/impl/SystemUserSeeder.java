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
public class SystemUserSeeder implements Seeder {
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
            seedSystemUsers();
            log.info("[UserSeeder] Hoàn tất khởi tạo!");
        } catch (Exception e) {
            throw new RuntimeException("[UserSeeder] Lỗi khởi tạo dữ liệu!", e);
        }
    }

    private void seedSystemUsers() {
        if (userRepository.count() > 1) return;
        List<User> usersToSave = new ArrayList<>();

        Stream.of(SystemAccount.MANAGER, SystemAccount.WAITER, SystemAccount.CHEF, SystemAccount.BAR)
                .forEach(account -> {
                    User user = prepareUserIfNotExist(account);
                    if (user != null) {
                        usersToSave.add(user);
                    }
                });

        if (!usersToSave.isEmpty()) {
            userRepository.saveAll(usersToSave);
            log.info("=> Khởi tạo thành công {} tài khoản hệ thống mới!", usersToSave.size());
        } else {
            log.info("=> Tất cả tài khoản hệ thống đã tồn tại sẵn.");
        }
    }

    private User prepareUserIfNotExist(SystemAccount account) {
        if (userRepository.existsByUsername(account.getUsername())
                || userRepository.existsByEmail(account.getEmail())
                || userRepository.existsByPhoneNumber(account.getPhoneNumber())
        ) return null;

        Role role = roleRepository.findById(account.getRoleName())
                .orElseThrow(() -> new IllegalStateException("Thất bại: Role " + account.getRoleName() + " chưa được định danh bởi SecuritySeeder"));

        User user = new User();
        user.setUsername(account.getUsername());
        user.setPassword(passwordEncoder.encode(account.getPassword()));
        user.setFullName(account.getFullName());
        user.setEmail(account.getEmail());
        user.setPhoneNumber(account.getPhoneNumber());
        user.setDob(account.getDob());
        user.setRoles(Set.of(role));
        user.setStatus(UserStatus.ACTIVE);

        log.info("  -> Khởi tạo tài khoản: '{}' | Vai trò: [{}]", account.getUsername(), account.getRoleName());
        return user;
    }
}
