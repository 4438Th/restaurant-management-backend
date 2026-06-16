
package com.hth4438.restaurant_management_backend.repository;

import com.hth4438.restaurant_management_backend.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, String> {
}
