package com.hth4438.restaurant_management_backend.modules.identity.entity;

import com.hth4438.restaurant_management_backend.common.base.SoftDeletable;
import com.hth4438.restaurant_management_backend.common.constant.business.UserStatus;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@FilterDef(name = "excludeDeletedUserFilter")
@Filter(name = "excludeDeletedUserFilter", condition = "deleted_at IS NULL")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class User extends AuditEntity implements SoftDeletable {
    @Id
    @Builder.Default
    @EqualsAndHashCode.Include
    String id = java.util.UUID.randomUUID().toString();

    @Column(unique = true, nullable = false)
    String username;

    @Column(nullable = false)
    String password;

    @Column(name = "full_name", nullable = false)
    String fullName;

    @Column(name = "phone_number", nullable = false, unique = true, length = 15)
    String phoneNumber;

    @Column(unique = true)
    String email;

    @Column(name = "dob")
    LocalDate dob;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    UserStatus status = UserStatus.PENDING;

    @ManyToMany
    @Builder.Default
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    Set<Role> roles = new HashSet<>();

    @Override
    public boolean isDeletedEntity() {
        return this.status == UserStatus.DELETED;
    }

    @Override
    public void applySoftDeleteState() {
        this.status = UserStatus.DELETED;
    }

    @Override
    public void restoreEntityState() {
        this.status = UserStatus.PENDING;
    }
}