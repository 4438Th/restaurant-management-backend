package com.hth4438.restaurant_management_backend.core.config;

import com.hth4438.restaurant_management_backend.common.constant.system.InitPermission;
import com.hth4438.restaurant_management_backend.common.constant.system.InitRole;
import com.hth4438.restaurant_management_backend.common.constant.system.SystemAccount;
import com.hth4438.restaurant_management_backend.common.constant.business.UserStatus;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import com.hth4438.restaurant_management_backend.modules.identity.repository.PermissionRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.RoleRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DataSeedingConfig {
    PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner initializeData(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PermissionRepository permissionRepository
    ) {
        return args -> {
            log.info("============== STARTING DATABASE SEEDING ==============");
            //  SEED ALL PERMISSIONS
            for (InitPermission initPerm : InitPermission.values()) {
                if (!permissionRepository.existsById(initPerm.getName())) {
                    Permission permission = Permission.builder()
                            .name(initPerm.getName())
                            .description(initPerm.getDescription())
                            .build();
                    permissionRepository.save(permission);
                    log.info("[SEED] Created Permission: {}", initPerm.getName());
                }
            }
            Permission viewUser = permissionRepository.findById(InitPermission.VIEW_USER.getName()).orElseThrow();
            Permission createOrder = permissionRepository.findById(InitPermission.CREATE_ORDER.getName()).orElseThrow();
            Permission manageMenu = permissionRepository.findById(InitPermission.MANAGE_MENU.getName()).orElseThrow();
            //  SEED ALL ROLES
            if (!roleRepository.existsById(InitRole.ADMIN)) {
                Set<Permission> allPermissions = new HashSet<>(permissionRepository.findAll());
                Role adminRole = Role.builder()
                        .name(InitRole.ADMIN)
                        .description("Super Administrator with total control over the system")
                        .permissions(allPermissions)
                        .build();
                roleRepository.save(adminRole);
                log.info("[SEED] Created Role: ADMIN (Full Permissions)");
            }
            if (!roleRepository.existsById(InitRole.MANAGER)) {
                Role managerRole = Role.builder()
                        .name(InitRole.MANAGER)
                        .description("Restaurant Manager - handles operations and menu setup")
                        .permissions(Set.of(viewUser, manageMenu, createOrder))
                        .build();
                roleRepository.save(managerRole);
                log.info("[SEED] Created Role: MANAGER");
            }
            if (!roleRepository.existsById(InitRole.WAITER)) {
                Role waiterRole = Role.builder()
                        .name(InitRole.WAITER)
                        .description("Service Staff - takes customer orders")
                        .permissions(Set.of(createOrder))
                        .build();
                roleRepository.save(waiterRole);
                log.info("[SEED] Created Role: WAITER");
            }
            seedEmptyRoleIfNotExist(roleRepository, InitRole.CASHIER, "Cashier Counter Staff - billing processing");
            seedEmptyRoleIfNotExist(roleRepository, InitRole.CHEF, "Kitchen Main Chef - dish management");
            seedEmptyRoleIfNotExist(roleRepository, InitRole.BAR, "Bartender Staff - drink preparation");
            //  SEED ADMIN
            var adminInfo = SystemAccount.ADMIN;
            if (!userRepository.existsByUsername(adminInfo.getUsername())) {
                Role adminRole = roleRepository.findById(InitRole.ADMIN).orElseThrow();
                User adminUser = User.builder()
                        .username(adminInfo.getUsername())
                        .password(passwordEncoder.encode(adminInfo.getPassword()))
                        .fullName(adminInfo.getFullName())
                        .dob(adminInfo.getDob())
                        .phoneNumber(adminInfo.getPhoneNumber())
                        .email(adminInfo.getEmail())
                        .status(UserStatus.ACTIVE)
                        .roles(Set.of(adminRole))
                        .build();
                userRepository.save(adminUser);
                log.info("[SEED] Admin created successfully");
                log.info(">>>>>> CREDENTIALS: Username: '{}' | Password: '{}' <<<<<<", adminInfo.getUsername(), adminInfo.getPassword());
            }

            log.info("============== DATABASE SEEDING COMPLETED SUCCESSFULLY ==============");
        };
    }

    private void seedEmptyRoleIfNotExist(RoleRepository roleRepo, String roleName, String description) {
        if (!roleRepo.existsById(roleName)) {
            Role role = Role.builder()
                    .name(roleName)
                    .description(description)
                    .permissions(new HashSet<>())
                    .build();
            roleRepo.save(role);
            log.info("[SEED] Created Role: {}", roleName);
        }
    }
}
