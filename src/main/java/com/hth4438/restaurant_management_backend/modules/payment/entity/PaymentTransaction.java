package com.hth4438.restaurant_management_backend.modules.payment.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionType;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "payment_transactions", indexes = {
        @Index(name = "idx_tx_code", columnList = "transactionCode"),
        @Index(name = "idx_tx_invoice_id", columnList = "invoice_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentTransaction extends AuditEntity {

    @Id
    @Builder.Default
    String id = java.util.UUID.randomUUID().toString();

    @Column(nullable = false, unique = true, length = 50)
    String transactionCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    Invoice invoice;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    TransactionType type = TransactionType.PAYMENT;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal amount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    TransactionStatus status = TransactionStatus.PENDING;

    @Column(length = 100)
    String externalRefNo;

    @Column(length = 50)
    String cashierId;

    @Column(length = 255)
    String note;

    // Domain Logic Methods

    public void markSuccess() {
        this.status = TransactionStatus.SUCCESS;
        if (this.invoice != null) {
            this.invoice.recalculatePaidAmount();
        }
    }

    public void markFailed() {
        this.status = TransactionStatus.FAILED;
    }

    public boolean isSuccess() {
        return this.status == TransactionStatus.SUCCESS;
    }
}