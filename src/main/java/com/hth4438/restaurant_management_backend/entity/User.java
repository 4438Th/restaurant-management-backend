package com.hth4438.restaurant_management_backend.entity;

import com.hth4438.restaurant_management_backend.common.status.UserStatus;
import com.hth4438.restaurant_management_backend.entity.audit.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "\"user\"")
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@SQLRestriction("deleted_at IS NULL")
public class User extends AuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    String id;
    @Column(unique = true, nullable = false)
    String username;
    String password;
    String fullName;
    String phoneNumber;
    String email;
    LocalDate dob;
    @Builder.Default
    @Enumerated(EnumType.STRING)
    UserStatus status = UserStatus.PENDING;
    @ManyToMany
    @Builder.Default
    Set<Role> roles = new HashSet<>();
}
