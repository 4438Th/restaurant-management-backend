package com.hth4438.restaurant_management_backend.modules.payment.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "invoices", indexes = {
        @Index(name = "idx_invoice_target", columnList = "targetType, targetId"),
        @Index(name = "idx_invoice_code", columnList = "invoiceCode")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Invoice extends AuditEntity {

    @Id
    @Builder.Default
    String id = java.util.UUID.randomUUID().toString();

    @Column(nullable = false, unique = true, length = 50)
    String invoiceCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    InvoiceType targetType;

    @Column(nullable = false, length = 50)
    String targetId;

    @Column(length = 50)
    String customerId;

    @Column(length = 100)
    String customerName;

    @Column(length = 20)
    String customerPhone;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal subTotal = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal discountAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal taxAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal finalAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal paidAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    InvoiceStatus status = InvoiceStatus.UNPAID;

    @Column(length = 500)
    String note;

    @Builder.Default
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    List<PaymentTransaction> transactions = new ArrayList<>();

    // Domain Logic Methods

    public void recalculateFinalAmount() {
        BigDecimal sub = Optional.ofNullable(this.subTotal).orElse(BigDecimal.ZERO);
        BigDecimal disc = Optional.ofNullable(this.discountAmount).orElse(BigDecimal.ZERO);
        BigDecimal tax = Optional.ofNullable(this.taxAmount).orElse(BigDecimal.ZERO);

        BigDecimal calculated = sub.subtract(disc).add(tax);
        this.finalAmount = calculated.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : calculated;
    }

    public BigDecimal getRemainingAmount() {
        BigDecimal finalAmt = Optional.ofNullable(this.finalAmount).orElse(BigDecimal.ZERO);
        BigDecimal paidAmt = Optional.ofNullable(this.paidAmount).orElse(BigDecimal.ZERO);
        BigDecimal remaining = finalAmt.subtract(paidAmt);
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    public void addTransaction(PaymentTransaction transaction) {
        transactions.add(transaction);
        transaction.setInvoice(this);
    }

    public void recalculatePaidAmount() {
        this.paidAmount = transactions.stream()
                .filter(tx -> tx.getStatus() == com.hth4438.restaurant_management_backend.common.constant.business.TransactionStatus.SUCCESS)
                .map(tx -> tx.getType() == com.hth4438.restaurant_management_backend.common.constant.business.TransactionType.PAYMENT
                        ? tx.getAmount()
                        : tx.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        updateStatusBasedOnPaidAmount();
    }

    private void updateStatusBasedOnPaidAmount() {
        if (this.status == InvoiceStatus.CANCELLED) return;

        if (this.paidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            this.status = InvoiceStatus.UNPAID;
        } else if (this.paidAmount.compareTo(this.finalAmount) >= 0) {
            this.status = InvoiceStatus.PAID;
        } else {
            this.status = InvoiceStatus.PARTIALLY_PAID;
        }
    }

    public boolean isPayable() {
        return this.status == InvoiceStatus.UNPAID || this.status == InvoiceStatus.PARTIALLY_PAID;
    }
}