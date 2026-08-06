package com.hth4438.restaurant_management_backend.modules.reservation.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.CursorPageResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCancelRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCreateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationFilterRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.service.TableReservationService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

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
    public ApiResponse<CursorPageResponse<TableReservationResponse>> getAll(@Valid @ModelAttribute TableReservationFilterRequest request) {
        return ApiResponse.<CursorPageResponse<TableReservationResponse>>builder()
                .result(tableReservationService.getAll(request))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<TableReservationResponse> update(@PathVariable String id, @Valid @RequestBody TableReservationUpdateRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.update(id, request))
                .build();
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<TableReservationResponse> confirm(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.confirm(id))
                .build();
    }

//
//    @PostMapping("/{id}/delay")
//    public ApiResponse<TableReservationResponse> delay(@PathVariable String id) {
//        return ApiResponse.<TableReservationResponse>builder()
//                .result(tableReservationService.delay(id))
//                .build();
//    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<TableReservationResponse> cancel(@PathVariable String id, @Valid @RequestBody TableReservationCancelRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.cancel(id, request))
                .build();
    }

    @PostMapping("/{id}/arrive")
    public ApiResponse<TableReservationResponse> arrive(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.arrive(id))
                .build();
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<TableReservationResponse> complete(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.complete(id))
                .build();
    }

    @PostMapping("/{id}/no-show")
    public ApiResponse<TableReservationResponse> noShow(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.noShow(id))
                .build();
    }
}