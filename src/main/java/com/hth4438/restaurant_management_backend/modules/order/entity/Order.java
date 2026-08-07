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
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Order extends AuditEntity {

    @Id
    @Builder.Default
    @EqualsAndHashCode.Include
    String id = java.util.UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    Table table;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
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

    public void updateTotalAmount(BigDecimal price, int oldQty, int newQty) {
        BigDecimal currentTotal = Optional.ofNullable(this.totalAmount).orElse(BigDecimal.ZERO);
        BigDecimal diff = price.multiply(BigDecimal.valueOf(newQty - oldQty));
        this.totalAmount = currentTotal.add(diff);
    }

    public void addTotalAmount(BigDecimal amount) {
        BigDecimal currentTotal = Optional.ofNullable(this.totalAmount).orElse(BigDecimal.ZERO);
        this.totalAmount = currentTotal.add(amount);
    }

    public void subtractTotalAmount(BigDecimal amount) {
        BigDecimal currentTotal = Optional.ofNullable(this.totalAmount).orElse(BigDecimal.ZERO);
        BigDecimal newTotal = currentTotal.subtract(amount);
        this.totalAmount = newTotal.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newTotal;
    }
}