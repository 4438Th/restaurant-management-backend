package com.hth4438.restaurant_management_backend.modules.identity.repository;

import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {
    boolean existsByUsername(String username);

    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdIncludeDeleted(@Param("id") String id);

    @Query("SELECT u FROM User u WHERE u.deletedAt IS NOT NULL " +
            "AND (:search IS NULL OR :search = '' " +
            "     OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "     OR LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> findTrashWithFilter(@Param("search") String search, Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailAndIdNot(String email, String id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, String id);
}
