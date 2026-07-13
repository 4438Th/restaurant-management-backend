package com.hth4438.restaurant_management_backend.modules.reservation.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import java.time.LocalDateTime;

@Entity
@jakarta.persistence.Table(name = "table_reservations")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@SQLRestriction("deleted_at IS NULL")
public class TableReservation extends AuditEntity {
    @Id
    @Builder.Default
    @EqualsAndHashCode.Include
    String id = java.util.UUID.randomUUID().toString();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    Table table;
    @Column(nullable = false)
    String customerName;
    @Column(nullable = false, length = 15)
    String customerPhone;
    @Column(nullable = false)
    Integer guestCount;
    @Column(nullable = false)
    LocalDateTime reservationTime;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    TableReservationStatus status = TableReservationStatus.PENDING;
    @Column(length = 255)
    String note;
}
