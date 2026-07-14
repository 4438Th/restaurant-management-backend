package com.hth4438.restaurant_management_backend.modules.reservation.controller;

import com.hth4438.restaurant_management_backend.common.dto.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.CursorPageResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCancelRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCreateRequest;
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
    ApiResponse<TableReservationResponse> create(@Valid @RequestBody TableReservationCreateRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<CursorPageResponse<TableReservationResponse>> getAll(
            @RequestParam(value = "cursor", required = false) String cursor,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status
    ) {
        return ApiResponse.<CursorPageResponse<TableReservationResponse>>builder()
                .result(tableReservationService.getAll(cursor, size, search, status))
                .build();
    }

    @PatchMapping("/{id}")
    ApiResponse<TableReservationResponse> update(@PathVariable String id, @Valid @RequestBody TableReservationUpdateRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.update(id, request))
                .build();
    }

    @PostMapping("/{id}/arrive")
    ApiResponse<TableReservationResponse> arrive(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.arrive(id))
                .build();
    }

    @PostMapping("/{id}/cancel")
    ApiResponse<TableReservationResponse> cancel(@PathVariable String id, @Valid @RequestBody TableReservationCancelRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.cancel(id, request))
                .build();
    }

    @PostMapping("/{id}/complete")
    ApiResponse<TableReservationResponse> complete(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.complete(id))
                .build();
    }

    @PostMapping("/{id}/no-show")
    ApiResponse<TableReservationResponse> noShow(@PathVariable String id) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.noShow(id))
                .build();
    }
}
