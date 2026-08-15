package com.hth4438.restaurant_management_backend.modules.table.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableCreateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableFilterRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateStatusRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableResponse;
import com.hth4438.restaurant_management_backend.modules.table.service.TableService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/tables")
public class TableController {

    TableService tableService;

    @PostMapping
    public ApiResponse<TableResponse> create(@Valid @RequestBody TableCreateRequest request) {
        return ApiResponse.<TableResponse>builder()
                .result(tableService.create(request))
                .build();
    }

    @GetMapping
    public ApiResponse<OffsetPageResponse<TableResponse>> getAll(@Valid @ModelAttribute TableFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<TableResponse>>builder()
                .result(tableService.getAll(request))
                .build();
    }

    // --- CÁC ENDPOINT ĐƯỜNG DẪN CỐ ĐỊNH (STATIC PATHS) ĐẶT LÊN TRƯỚC ---
    @GetMapping("/trash")
    public ApiResponse<OffsetPageResponse<TableResponse>> getTrash(@Valid @ModelAttribute TableFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<TableResponse>>builder()
                .result(tableService.getTrash(request))
                .build();
    }

    @GetMapping("/analytics")
    public ApiResponse<TableAnalyticsResponse> getAnalytics() {
        return ApiResponse.<TableAnalyticsResponse>builder()
                .result(tableService.getAnalytics())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<TableResponse> getById(@PathVariable String id) {
        return ApiResponse.<TableResponse>builder()
                .result(tableService.getById(id))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<TableResponse> update(
            @PathVariable String id,
            @Valid @RequestBody TableUpdateRequest request) {
        return ApiResponse.<TableResponse>builder()
                .result(tableService.update(id, request))
                .build();
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<TableResponse> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody TableUpdateStatusRequest request) {
        return ApiResponse.<TableResponse>builder()
                .result(tableService.updateStatus(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        tableService.delete(id);
        return ApiResponse.<String>builder()
                .result("Table has been deleted")
                .build();
    }

    @PostMapping("/{id}/restore")
    public ApiResponse<String> restore(@PathVariable String id) {
        tableService.restore(id);
        return ApiResponse.<String>builder()
                .result("Table has been restored")
                .build();
    }
}