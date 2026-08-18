package com.hth4438.restaurant_management_backend.modules.payment.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.PaymentTransactionCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.PaymentTransactionFilterRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.response.PaymentTransactionResponse;
import com.hth4438.restaurant_management_backend.modules.payment.service.PaymentTransactionService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/payment-transactions")
public class PaymentTransactionController {

    PaymentTransactionService paymentTransactionService;

    @PostMapping
    public ApiResponse<PaymentTransactionResponse> processTransaction(
            @Valid @RequestBody PaymentTransactionCreateRequest request) {
        return ApiResponse.<PaymentTransactionResponse>builder()
                .result(paymentTransactionService.processTransaction(request))
                .build();
    }

    @GetMapping
    public ApiResponse<OffsetPageResponse<PaymentTransactionResponse>> getAll(
            @Valid @ModelAttribute PaymentTransactionFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<PaymentTransactionResponse>>builder()
                .result(paymentTransactionService.getAll(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<PaymentTransactionResponse> getById(@PathVariable String id) {
        return ApiResponse.<PaymentTransactionResponse>builder()
                .result(paymentTransactionService.getById(id))
                .build();
    }
}