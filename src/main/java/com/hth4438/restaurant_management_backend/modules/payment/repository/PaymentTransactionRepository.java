package com.hth4438.restaurant_management_backend.modules.payment.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.TransactionStatus;
import com.hth4438.restaurant_management_backend.modules.payment.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, String>, JpaSpecificationExecutor<PaymentTransaction> {

    Optional<PaymentTransaction> findByTransactionCode(String transactionCode);

    Optional<PaymentTransaction> findByExternalRefNo(String externalRefNo);

    List<PaymentTransaction> findByInvoiceId(String invoiceId);

    List<PaymentTransaction> findByInvoiceIdAndStatus(String invoiceId, TransactionStatus status);
}