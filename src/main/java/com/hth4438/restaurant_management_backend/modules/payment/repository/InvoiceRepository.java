package com.hth4438.restaurant_management_backend.modules.payment.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.modules.payment.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String>, JpaSpecificationExecutor<Invoice> {

    Optional<Invoice> findByInvoiceCode(String invoiceCode);

    Optional<Invoice> findByTargetTypeAndTargetId(InvoiceType targetType, String targetId);

    List<Invoice> findByTargetTypeAndTargetIdAndStatus(InvoiceType targetType, String targetId, InvoiceStatus status);

    boolean existsByTargetTypeAndTargetIdAndStatusNotIn(InvoiceType targetType, String targetId, Collection<InvoiceStatus> statuses);

    @Query("SELECT i FROM Invoice i WHERE i.targetType = :targetType AND i.targetId = :targetId AND i.status NOT IN :finishedStatuses")
    Optional<Invoice> findActiveInvoiceByTarget(
            @Param("targetType") InvoiceType targetType,
            @Param("targetId") String targetId,
            @Param("finishedStatuses") Collection<InvoiceStatus> finishedStatuses
    );
}