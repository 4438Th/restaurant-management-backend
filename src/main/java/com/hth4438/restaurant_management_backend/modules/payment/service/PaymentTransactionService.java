package com.hth4438.restaurant_management_backend.modules.payment.service;

import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.PaymentTransactionCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.PaymentTransactionFilterRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.response.PaymentTransactionResponse;
import com.hth4438.restaurant_management_backend.modules.payment.entity.Invoice;
import com.hth4438.restaurant_management_backend.modules.payment.entity.PaymentTransaction;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoicePaidEvent;
import com.hth4438.restaurant_management_backend.modules.payment.mapper.PaymentTransactionMapper;
import com.hth4438.restaurant_management_backend.modules.payment.repository.PaymentTransactionRepository;
import com.hth4438.restaurant_management_backend.modules.payment.repository.PaymentTransactionSpecification;
import com.hth4438.restaurant_management_backend.modules.payment.strategy.PaymentStrategy;
import com.hth4438.restaurant_management_backend.modules.payment.strategy.PaymentStrategyFactory;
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

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class PaymentTransactionService {

    PaymentTransactionRepository transactionRepository;
    PaymentTransactionMapper transactionMapper;
    InvoiceService invoiceService;
    PaymentStrategyFactory strategyFactory;

    ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public PaymentTransaction getEntityById(String id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TRANSACTION_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public PaymentTransactionResponse getById(String id) {
        PaymentTransaction transaction = getEntityById(id);
        return transactionMapper.toPaymentTransactionResponse(transaction);
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<PaymentTransactionResponse> getAll(PaymentTransactionFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<PaymentTransaction> spec = Specification.where(PaymentTransactionSpecification.hasSearchText(request.getSearch()))
                .and(PaymentTransactionSpecification.hasInvoiceId(request.getInvoiceId()))
                .and(PaymentTransactionSpecification.hasStatus(request.getStatus()))
                .and(PaymentTransactionSpecification.hasType(request.getType()))
                .and(PaymentTransactionSpecification.hasPaymentMethod(request.getPaymentMethod()))
                .and(PaymentTransactionSpecification.createdBetween(request.getFromDate(), request.getToDate()));

        return PageUtils.toOffsetPage(transactionRepository, spec, pageable, transactionMapper::toPaymentTransactionResponse);
    }

    public PaymentTransactionResponse processTransaction(PaymentTransactionCreateRequest request) {

        Invoice invoice = invoiceService.getEntityById(request.getInvoiceId());

        if (!invoice.isPayable()) {
            throw new AppException(ErrorCode.INVOICE_NOT_PAYABLE);
        }

        PaymentTransaction transaction = transactionMapper.toPaymentTransaction(request);
        transaction.setTransactionCode(generateTransactionCode());
        transaction.setInvoice(invoice);

        PaymentStrategy strategy = strategyFactory.getStrategy(request.getPaymentMethod());
        strategy.process(transaction, invoice, request);

        PaymentTransaction savedTx = transactionRepository.save(transaction);

        if (savedTx.isSuccess()) {
            eventPublisher.publishEvent(new InvoicePaidEvent(
                    invoice.getId(),
                    invoice.getTargetType(),
                    invoice.getTargetId(),
                    savedTx.getAmount(),
                    invoice.getStatus(),
                    request.getPaymentMethod(),
                    savedTx.getId()
            ));
        }

        log.info("Xử lý giao dịch thanh toán thành công: {}", savedTx.getTransactionCode());
        return transactionMapper.toPaymentTransactionResponse(savedTx);
    }

    private String generateTransactionCode() {
        return "TXN-" + Instant.now().toEpochMilli();
    }
}