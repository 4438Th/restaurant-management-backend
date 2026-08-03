
package com.hth4438.restaurant_management_backend.modules.identity.repository;

import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PermissionRepository extends JpaRepository<Permission, String>, JpaSpecificationExecutor<Permission> {
}
