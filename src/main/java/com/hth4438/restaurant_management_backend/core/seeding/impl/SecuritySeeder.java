package com.hth4438.restaurant_management_backend.core.seeding.impl;

import com.hth4438.restaurant_management_backend.core.seeding.Seeder;
import com.hth4438.restaurant_management_backend.core.seeding.preset.PermissionPreset;
import com.hth4438.restaurant_management_backend.core.seeding.preset.RoleMatrixPreset;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.identity.repository.PermissionRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile({"prod","dev"})
public class SecuritySeeder implements Seeder {
    PermissionRepository permissionRepository;
    RoleRepository roleRepository;

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void seed() {
        log.info("[SecuritySeeder] Khởi tạo dữ liệu bảo mật hệ thống...");
        try {
            Map<String, Permission> permissionMap = syncPermissions();
            syncRoles(permissionMap);
            log.info("[SecuritySeeder] Hoàn tất khởi tạo dữ liệu bảo mật hệ thống!");
        } catch (Exception e) {
            throw new RuntimeException("Lỗi nghiêm trọng khi khởi tạo dữ liệu bảo mật!", e);
        }
    }

    private Map<String, Permission> syncPermissions() throws IllegalAccessException {
        Set<String> existingPermissionIds = permissionRepository.findAll().stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());

        Field[] fields = PermissionPreset.class.getDeclaredFields();
        List<Permission> newPermissions = new ArrayList<>();

        for (Field field : fields) {
            if (field.getType() == String.class) {
                String permName = (String) field.get(null);
                if (!existingPermissionIds.contains(permName)) {
                    Permission permission = new Permission();
                    permission.setName(permName);
                    permission.setDescription("Quyền thực hiện " + permName);
                    newPermissions.add(permission);
                }
            }
        }

        if (!newPermissions.isEmpty()) {
            permissionRepository.saveAll(newPermissions);
            log.info("=> Khởi tạo thành công {} quyền hạn hệ thống!", newPermissions.size());
        } else {
            log.info("=> Tất cả quyền hạn đã tồn tại sẵn.");
        }
        return permissionRepository.findAll().stream()
                .collect(Collectors.toMap(Permission::getName, p -> p));
    }

    private void syncRoles(Map<String, Permission> permissionMap) {
        Set<String> existingRoleIds = roleRepository.findAll().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        List<Role> newRoles = new ArrayList<>();

        for (RoleMatrixPreset.RolePreset preset : RoleMatrixPreset.ROLES) {
            if (existingRoleIds.contains(preset.name())) {
                continue;
            }

            Role role = new Role();
            role.setName(preset.name());
            role.setDescription(preset.description());

            Set<Permission> rolePermissions = new HashSet<>();
            for (String permName : preset.permissions()) {
                Permission dbPermission = permissionMap.get(permName);
                if (dbPermission != null) {
                    rolePermissions.add(dbPermission);
                }
            }

            role.setPermissions(rolePermissions);
            newRoles.add(role);
            log.info("  -> Khởi tạo vai trò {}", role.getName());
            if (role.getPermissions().isEmpty()) {
                log.info("      Quyền hạn: [ALL PERMISSIONS]");
            } else {
                String joinedPerms = role.getPermissions().stream()
                        .map(Permission::getName)
                        .collect(Collectors.joining(", "));
                log.info("      Quyền hạn: [{}]", joinedPerms);
            }
        }

        if (!newRoles.isEmpty()) {
            roleRepository.saveAll(newRoles);
            log.info("=> Khởi tạo thành công {} vai trò mới vào hệ thống!", newRoles.size());
        } else {
            log.info("=> Tất cả vai trò hệ thống đã tồn tại đầy đủ.");
        }
    }
}
