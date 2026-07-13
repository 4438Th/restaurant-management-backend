package com.hth4438.restaurant_management_backend.modules.reservation.controller;

import com.hth4438.restaurant_management_backend.common.dto.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCreateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.service.TableReservationService;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationUpdateRequest;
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
    ApiResponse<PageResponse<TableReservationResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status
    ) {
        return ApiResponse.<PageResponse<TableReservationResponse>>builder()
                .result(tableReservationService.getAll(page, size, search, status))
                .build();
    }

    @PatchMapping("/{id}")
    ApiResponse<TableReservationResponse> update(@PathVariable String id, @Valid @RequestBody TableReservationUpdateRequest request) {
        return ApiResponse.<TableReservationResponse>builder()
                .result(tableReservationService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<String> delete(@PathVariable String id) {
        tableReservationService.delete(id);
        return ApiResponse.<String>builder()
                .result("Table reservation has been deleted")
                .build();
    }

    @PostMapping("/{id}/restore")
    ApiResponse<String> restore(@PathVariable String id) {
        tableReservationService.restore(id);
        return ApiResponse.<String>builder()
                .result("Table has been restored")
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<PageResponse<TableReservationResponse>> getTrash(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search
    ) {
        return ApiResponse.<PageResponse<TableReservationResponse>>builder()
                .result(tableReservationService.getTrash(page, size, search))
                .build();
    }
}
