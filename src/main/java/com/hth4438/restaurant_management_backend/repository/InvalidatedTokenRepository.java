package com.hth4438.restaurant_management_backend.repository;

import com.hth4438.restaurant_management_backend.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {
}
