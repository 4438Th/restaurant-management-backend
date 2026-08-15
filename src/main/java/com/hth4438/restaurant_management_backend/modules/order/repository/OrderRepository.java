package com.hth4438.restaurant_management_backend.modules.order.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {

    boolean existsByTableIdAndStatusNotIn(String tableId, Collection<OrderStatus> statuses);

    @Query("SELECT o FROM Order o WHERE o.table.id = :tableId AND o.status NOT IN :finishedStatuses")
    Optional<Order> findActiveOrderByTableId(
            @Param("tableId") String tableId,
            @Param("finishedStatuses") Collection<OrderStatus> finishedStatuses
    );

    Optional<Order> findByReservationId(String reservationId);
}