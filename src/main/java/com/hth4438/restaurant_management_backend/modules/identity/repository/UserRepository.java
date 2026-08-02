package com.hth4438.restaurant_management_backend.modules.identity.repository;

import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {

    boolean existsByUsername(String username);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailAndIdNot(String email, String id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, String id);

    @Query(value = "SELECT * FROM users WHERE id = :id AND deleted_at IS NOT NULL", nativeQuery = true)
    Optional<User> findDeletedById(@Param("id") String id);

    @Query(value = "SELECT * FROM users WHERE deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR :search = '' " +
            "OR LOWER(full_name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(username) LIKE LOWER(CONCAT('%', :search, '%')))",
            countQuery = "SELECT COUNT(*) FROM users WHERE deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR :search = '' " +
                    "OR LOWER(full_name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                    "OR LOWER(username) LIKE LOWER(CONCAT('%', :search, '%')))",
            nativeQuery = true)
    Page<User> findTrashWithFilter(@Param("search") String search, Pageable pageable);
}