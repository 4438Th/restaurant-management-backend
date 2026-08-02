package com.hth4438.restaurant_management_backend.modules.table.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import com.hth4438.restaurant_management_backend.common.contract.SoftDeletable;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@jakarta.persistence.Table(name = "tables")
@SQLDelete(sql = "UPDATE tables SET deleted_at = NOW(), status = 'DELETED' WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Table extends AuditEntity implements SoftDeletable {
    @Id
    @Builder.Default
    @EqualsAndHashCode.Include
    String id = java.util.UUID.randomUUID().toString();

    @Column(nullable = false, unique = true)
    String tableName;

    @Column(nullable = false)
    Integer capacity;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    TableType type = TableType.STANDARD;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    TableArea area = TableArea.MAIN_HALL;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    TableStatus status = TableStatus.AVAILABLE;

    @Override
    public boolean isDeleted() {
        return getDeletedAt() != null || getStatus() == TableStatus.DELETED;
    }

    @Override
    public void softDelete() {
        setStatus(TableStatus.DELETED);
    }

    @Override
    public void restore() {
        this.setDeletedAt(null);
        this.setDeletedBy(null);
        this.setStatus(TableStatus.MAINTENANCE);
    }
}