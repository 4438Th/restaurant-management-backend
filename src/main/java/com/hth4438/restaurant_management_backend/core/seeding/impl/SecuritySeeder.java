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
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SecuritySeeder implements Seeder {
    PermissionRepository permissionRepository;
    RoleRepository roleRepository;

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    @Transactional
    public void seed() {
        log.info("[SecuritySeeder] Khởi tạo dữ liệu bảo mật hệ thống...");
        try {
            Map<String, Permission> permissionMap = syncPermissions();
            syncRoles(permissionMap);
            log.info("[SecuritySeeder] Hoàn tất khởi tạo dữ liệu bảo mật hệ thống!");
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khởi tạo dữ liệu bảo mật!", e);
        }
    }

    private Map<String, Permission> syncPermissions() throws IllegalAccessException {
        Field[] fields = PermissionPreset.class.getDeclaredFields();
        int createdCount = 0;
        for (Field field : fields) {
            if (field.getType() == String.class) {
                String permName = (String) field.get(null);

                if (!permissionRepository.existsById(permName)) {
                    Permission permission = new Permission();
                    permission.setName(permName);
                    permission.setDescription("Quyền thực hiện " + permName);
                    permissionRepository.save(permission);
                    createdCount++;
                }
            }
        }
        if (createdCount > 0) {
            log.info("=> Khởi tạo thành công {} quyền hệ thống!", createdCount);
        } else {
            log.info("=> Tất cả quyền hạn đã tồn tại.");
        }

        return permissionRepository.findAll().stream()
                .collect(Collectors.toMap(Permission::getName, p -> p));
    }

    private void syncRoles(Map<String, Permission> permissionMap) {
        int createdCount = 0;

        for (RoleMatrixPreset.RolePreset preset : RoleMatrixPreset.ROLES) {
            if (roleRepository.existsById(preset.name())) {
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
            roleRepository.save(role);
            createdCount++;

            log.info("  Khởi tạo vai trò: [{}] - {}", preset.name(), preset.description());
            if (preset.permissions().isEmpty()) {
                log.info("  -> Quyền hạn: [ALL PERMISSIONS]");
            } else {
                String joinedPerms = String.join(", ", preset.permissions());
                log.info("  -> Tổng số quyền: {} | Chi tiết: [{}]", preset.permissions().size(), joinedPerms);
            }
        }

        if (createdCount > 0) {
            log.info("=> Khởi tạo thành công {} vai trò hệ thống!", createdCount);
        } else {
            log.info("=> Tất cả vai trò đã tồn tại.");
        }
    }
}
