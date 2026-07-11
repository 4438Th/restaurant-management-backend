package com.hth4438.restaurant_management_backend.modules.table;

import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TableMapper {

    Table toTable(TableCreateRequest request);

    TableResponse toTableResponse(Table table);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateTable(TableUpdateRequest request, @MappingTarget Table table);
}