package com.hth4438.restaurant_management_backend.modules.payment.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceCancelRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceFilterRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.response.InvoiceResponse;
import com.hth4438.restaurant_management_backend.modules.payment.service.InvoiceService;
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
@RequestMapping("/invoices")
public class InvoiceController {

    InvoiceService invoiceService;

    @PostMapping
    public ApiResponse<InvoiceResponse> create(@Valid @RequestBody InvoiceCreateRequest request) {
        return ApiResponse.<InvoiceResponse>builder()
                .result(invoiceService.create(request))
                .build();
    }

    @GetMapping
    public ApiResponse<OffsetPageResponse<InvoiceResponse>> getAll(@Valid @ModelAttribute InvoiceFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<InvoiceResponse>>builder()
                .result(invoiceService.getAll(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<InvoiceResponse> getById(@PathVariable String id) {
        return ApiResponse.<InvoiceResponse>builder()
                .result(invoiceService.getById(id))
                .build();
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancelInvoice(
            @PathVariable String id,
            @Valid @RequestBody(required = false) InvoiceCancelRequest request) {
        String reason = (request != null) ? request.getReason() : null;
        invoiceService.cancelInvoice(id, reason);
        return ApiResponse.<Void>builder()
                .message("Invoice cancelled successfully")
                .build();
    }
}