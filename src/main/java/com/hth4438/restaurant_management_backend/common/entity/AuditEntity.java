package com.hth4438.restaurant_management_backend.common.entity;

import com.hth4438.restaurant_management_backend.common.contract.SoftDeletable;
import com.hth4438.restaurant_management_backend.common.contract.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreUpdate;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditEntity implements Auditable {
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    String createdBy;

    @LastModifiedDate
    @Column(name = "updated_at")
    Instant updatedAt;

    @LastModifiedBy
    @Column(name = "updated_by")
    String updatedBy;

    @Column(name = "deleted_at")
    Instant deletedAt;

    @Column(name = "deleted_by")
    String deletedBy;

//    @PreUpdate
//    public void handleSoftDeleteAudit() {
//        if (this instanceof SoftDeletable softDeletable) {
//            if (softDeletable.isDeleted()) {
//                if (this.deletedAt == null) {
//                    this.deletedAt = Instant.now();
//                    this.deletedBy = getCurrentUserAudit();
//                }
//            } else {
//                this.deletedAt = null;
//                this.deletedBy = null;
//            }
//        }
//    }
//
//    private String getCurrentUserAudit() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null ||
//                !authentication.isAuthenticated() ||
//                authentication instanceof AnonymousAuthenticationToken) {
//            return "SYSTEM";
//        }
//        return authentication.getName();
//    }
}
