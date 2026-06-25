package com.hth4438.restaurant_management_backend.modules.identity.repository;

import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, String> {
}
