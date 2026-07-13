package com.hth4438.restaurant_management_backend.modules.table.mapper;

import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableResponse;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableCreateRequest;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TableMapper {

    Table toTable(TableCreateRequest request);

    TableResponse toTableResponse(Table table);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateTable(TableUpdateRequest request, @MappingTarget Table table);
}