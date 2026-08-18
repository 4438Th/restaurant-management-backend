package com.hth4438.restaurant_management_backend.modules.payment.service;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceFilterRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.response.InvoiceResponse;
import com.hth4438.restaurant_management_backend.modules.payment.entity.Invoice;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoicePaidEvent;
import com.hth4438.restaurant_management_backend.modules.payment.mapper.InvoiceMapper;
import com.hth4438.restaurant_management_backend.modules.payment.repository.InvoiceRepository;
import com.hth4438.restaurant_management_backend.modules.payment.repository.InvoiceSpecification;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class InvoiceService {

    static List<InvoiceStatus> FINISHED_STATUSES = List.of(InvoiceStatus.PAID, InvoiceStatus.CANCELLED);

    InvoiceRepository invoiceRepository;
    InvoiceMapper invoiceMapper;
    ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public Invoice getEntityById(String id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.INVOICE_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getById(String id) {
        Invoice invoice = getEntityById(id);
        return invoiceMapper.toInvoiceResponse(invoice);
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<InvoiceResponse> getAll(InvoiceFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Invoice> spec = Specification.where(InvoiceSpecification.hasSearchText(request.getSearch()))
                .and(InvoiceSpecification.hasStatus(request.getStatus()))
                .and(InvoiceSpecification.hasTargetType(request.getTargetType()))
                .and(InvoiceSpecification.hasTargetId(request.getTargetId()))
                .and(InvoiceSpecification.hasCustomerId(request.getCustomerId()))
                .and(InvoiceSpecification.createdBetween(request.getFromDate(), request.getToDate()));

        return PageUtils.toOffsetPage(invoiceRepository, spec, pageable, invoiceMapper::toInvoiceResponse);
    }

    public InvoiceResponse create(InvoiceCreateRequest request) {
        boolean hasActiveInvoice = invoiceRepository.existsByTargetTypeAndTargetIdAndStatusNotIn(
                request.getTargetType(),
                request.getTargetId(),
                FINISHED_STATUSES
        );

        if (hasActiveInvoice) {
            throw new AppException(ErrorCode.ACTIVE_INVOICE_ALREADY_EXISTS);
        }

        Invoice invoice = invoiceMapper.toInvoice(request);
        invoice.setInvoiceCode(generateInvoiceCode());
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.recalculateFinalAmount();

        Invoice savedInvoice = invoiceRepository.save(invoice);
        return invoiceMapper.toInvoiceResponse(savedInvoice);
    }

    public void markAsPaid(String invoiceId, BigDecimal amountPaid, PaymentMethod paymentMethod,String transactionRef) {
        log.warn("Phương thức thanh toán tại markAsPaid: {}", paymentMethod);
        if (amountPaid == null || amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.AMOUNT_INVALID);
        }

        Invoice invoice = getEntityById(invoiceId);

        BigDecimal currentPaid = invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal newPaidAmount = currentPaid.add(amountPaid);
        invoice.setPaidAmount(newPaidAmount);

        BigDecimal finalAmount = invoice.getFinalAmount() != null ? invoice.getFinalAmount() : BigDecimal.ZERO;

        if (newPaidAmount.compareTo(finalAmount) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);

        eventPublisher.publishEvent(new InvoicePaidEvent(
                savedInvoice.getId(),
                savedInvoice.getTargetType(),
                savedInvoice.getTargetId(),
                amountPaid,
                savedInvoice.getStatus(),
                paymentMethod,
                transactionRef
        ));
    }

    public void cancelInvoice(String id, String reason) {
        Invoice invoice = getEntityById(id);

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new AppException(ErrorCode.PAID_INVOICE_CANNOT_BE_CANCELLED);
        }

        invoice.setStatus(InvoiceStatus.CANCELLED);
        if (reason != null && !reason.isBlank()) {
            invoice.setNote((invoice.getNote() != null ? invoice.getNote() + " | " : "") + "Hủy: " + reason);
        }

        invoiceRepository.save(invoice);
    }

    private String generateInvoiceCode() {
        return "INV-" + Instant.now().toEpochMilli();
    }
}