package com.hth4438.restaurant_management_backend.modules.table.repository;

public interface TableSummaryProjection {
    long getTotalCount();

    //    Status
    long getAvailableCount();

    long getOccupiedCount();

    long getReservedCount();

    long geMaintenanceCount();

    long getDeletedCount();

    //    Type
    long getStandardCount();

    long getBoothSofaCount();

    long getHighTopCount();

    long getRoundBanquetCount();

    //    Area
    long getMainHallCount();

    long getPrivateRoomCount();

    long getOutDoorCount();

    long getAirConditionedCount();

    long getRoofTopCount();
}
