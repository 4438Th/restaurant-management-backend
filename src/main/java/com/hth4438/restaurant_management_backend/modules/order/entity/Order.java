package com.hth4438.restaurant_management_backend.modules.order.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@jakarta.persistence.Table(name = "orders")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order extends AuditEntity {

    @Id
    @Builder.Default
    String id = java.util.UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id")
    Table table;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", unique = true)
    TableReservation reservation;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    OrderStatus status = OrderStatus.DRAFT;

    @Column(length = 100)
    String customerName;

    @Column(length = 20)
    String customerPhone;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal totalAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(precision = 12, scale = 2)
    BigDecimal depositAmount = BigDecimal.ZERO;

    @Column
    String cancelReason;

    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    List<OrderItem> items = new ArrayList<>();

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    public void addTotalAmount(BigDecimal amount) {
        if (amount != null) {
            this.totalAmount = Optional.ofNullable(this.totalAmount).orElse(BigDecimal.ZERO).add(amount);
        }
    }

    public void subtractTotalAmount(BigDecimal amount) {
        if (amount != null) {
            BigDecimal current = Optional.ofNullable(this.totalAmount).orElse(BigDecimal.ZERO);
            BigDecimal result = current.subtract(amount);
            this.totalAmount = result.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : result;
        }
    }

    public BigDecimal getRemainingAmount() {
        BigDecimal total = Optional.ofNullable(this.totalAmount).orElse(BigDecimal.ZERO);
        BigDecimal deposit = Optional.ofNullable(this.depositAmount).orElse(BigDecimal.ZERO);
        BigDecimal remaining = total.subtract(deposit);
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }
}