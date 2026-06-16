package com.hth4438.restaurant_management_backend.repository;

import com.hth4438.restaurant_management_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    boolean existsByUserName(String userName);
    Optional<User> findByUserName(String userName);
    @Query(value = "SELECT * FROM \"user\" WHERE id = :id", nativeQuery = true)
    Optional<User> findByIdIncludeDeleted(@Param("id") String id);
}
