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

    @Query(value = "SELECT * FROM \"user\" WHERE id = :id", nativeQuery = true)
    Optional<User> findByIdIncludeDeleted(@Param("id") String id);

    @Query(value = "SELECT * FROM \"user\" u WHERE u.deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR u.full_name ILIKE %:search% OR u.username ILIKE %:search%)" +
            "ORDER BY u.deleted_at DESC",
            countQuery = "SELECT count(*) FROM \"user\" u WHERE u.deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR u.full_name ILIKE %:search% OR u.username ILIKE %:search%)",
            nativeQuery = true)
    Page<User> findTrashWithFilter(@Param("search") String search, Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailAndIdNot(String email, String id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, String id);
}
