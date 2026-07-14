package com.hth4438.restaurant_management_backend.modules.table.controller;

import com.hth4438.restaurant_management_backend.common.dto.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableCreateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateRequest;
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
    ApiResponse<TableResponse> create(@Valid @RequestBody TableCreateRequest request) {
        return ApiResponse.<TableResponse>builder()
                .result(tableService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<OffsetPageResponse<TableResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "area", required = false) String area
    ) {
        return ApiResponse.<OffsetPageResponse<TableResponse>>builder()
                .result(tableService.getAll(page, size, search, status, type, area))
                .build();
    }

    @PatchMapping("/{id}")
    ApiResponse<TableResponse> update(@PathVariable String id, @Valid @RequestBody TableUpdateRequest request) {
        return ApiResponse.<TableResponse>builder()
                .result(tableService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<String> delete(@PathVariable String id) {
        tableService.delete(id);
        return ApiResponse.<String>builder()
                .result("Table has been deleted")
                .build();
    }

    @PostMapping("/{id}/restore")
    ApiResponse<String> restore(@PathVariable String id) {
        tableService.restore(id);
        return ApiResponse.<String>builder()
                .result("Table has been restored")
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<OffsetPageResponse<TableResponse>> getTrash(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search
    ) {
        return ApiResponse.<OffsetPageResponse<TableResponse>>builder()
                .result(tableService.getTrash(page, size, search))
                .build();
    }

    @GetMapping("/analytics")
    public ApiResponse<TableAnalyticsResponse> getAnalytics() {
        return ApiResponse.<TableAnalyticsResponse>builder()
                .result(tableService.getAnalytics())
                .build();
    }
}
