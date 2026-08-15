package com.hth4438.restaurant_management_backend.modules.reservation.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.CursorPageResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.*;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.service.TableReservationService;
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
@RequestMapping("/table-reservations")
public class TableReservationController {

    TableReservationService tableReservationService;


    @PostMapping
    public ApiResponse<TableReservationResponse> create(@Valid @RequestBody TableReservationCreateRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.create(request))
                .build();
    }

    @GetMapping
    public ApiResponse<CursorPageResponse<TableReservationResponse>> getAll(
            @Valid @ModelAttribute TableReservationFilterRequest request) {
        return ApiResponse.<CursorPageResponse<TableReservationResponse>>builder()
                .result(tableReservationService.getAll(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<TableReservationResponse> getById(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.getById(id))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<TableReservationResponse> update(
            @PathVariable String id,
            @Valid @RequestBody TableReservationUpdateRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.update(id, request))
                .build();
    }


    @PutMapping("/{id}/confirm-deposit")
    public ApiResponse<TableReservationResponse> confirmDeposit(
            @PathVariable String id,
            @Valid @RequestBody ConfirmDepositRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.confirmDeposit(id, request))
                .build();
    }

    @PutMapping("/{id}/check-in")
    public ApiResponse<TableReservationResponse> checkIn(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.checkIn(id))
                .build();
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<TableReservationResponse> cancel(
            @PathVariable String id,
            @Valid @RequestBody TableReservationCancelRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.cancel(id, request))
                .build();
    }

    @PutMapping("/{id}/no-show")
    public ApiResponse<TableReservationResponse> noShow(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.noShow(id))
                .build();
    }
}