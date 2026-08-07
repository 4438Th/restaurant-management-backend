package com.hth4438.restaurant_management_backend.modules.order.service;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.*;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderResponse;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.mapper.OrderMapper;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderRepository;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderSpecification;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class OrderService {

    OrderRepository orderRepository;
    OrderMapper orderMapper;
    TableRepository tableRepository;
    TableReservationRepository reservationRepository;
    OrderItemService orderItemService;

    public OrderResponse create(OrderCreateRequest request) {
        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

        List<OrderStatus> finishedStatuses = List.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED);
        boolean hasActiveOrder = orderRepository.existsByTableIdAndStatusNotIn(table.getId(), finishedStatuses);
        if (hasActiveOrder) {
            throw new AppException(ErrorCode.ORDER_ACTIVE_EXISTS_FOR_TABLE);
        }

        boolean isReservedTable = (table.getStatus() == TableStatus.RESERVED && StringUtils.hasText(request.getReservationId()));

        if (table.getStatus() != TableStatus.AVAILABLE && !isReservedTable) {
            throw new AppException(ErrorCode.TABLE_BOOKING_UNAVAILABLE);
        }

        Order order = orderMapper.toOrder(request);
        order.setTable(table);
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalAmount(BigDecimal.ZERO);

        if (StringUtils.hasText(request.getReservationId())) {
            TableReservation reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

            order.setReservation(reservation);

            if (!StringUtils.hasText(order.getCustomerName())) {
                order.setCustomerName(reservation.getCustomerName());
            }
            if (!StringUtils.hasText(order.getCustomerPhone())) {
                order.setCustomerPhone(reservation.getCustomerPhone());
            }

            if (reservation.getStatus() != TableReservationStatus.ARRIVED) {
                reservation.setStatus(TableReservationStatus.ARRIVED);
            }
        }

        Order savedOrder = orderRepository.save(order);

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            orderItemService.createBatch(savedOrder.getId(), request.getItems());
        }

        table.setStatus(TableStatus.OCCUPIED);

        return getById(savedOrder.getId());
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<OrderResponse> getAll(OrderFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Order> spec = Specification.where(OrderSpecification.hasSearchText(request.getSearch()))
                .and(OrderSpecification.hasStatus(request.getStatus()))
                .and(OrderSpecification.hasTableId(request.getTableId()))
                .and(OrderSpecification.hasReservationId(request.getReservationId()))
                .and(OrderSpecification.hasCustomerName(request.getCustomerName()))
                .and(OrderSpecification.hasCustomerPhone(request.getCustomerPhone()))
                .and(OrderSpecification.createdBetween(request.getFromDate(), request.getToDate()));

        return PageUtils.toOffsetPage(orderRepository, spec, pageable, orderMapper::toOrderResponse);
    }
    
    @Transactional(readOnly = true)
    public OrderResponse getById(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));
        return orderMapper.toOrderResponse(order);
    }

    public OrderResponse updateOrderInfo(String id, OrderUpdateInfoRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }

        TableReservation reservation = null;
        if (StringUtils.hasText(request.getReservationId())) {
            reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));
            order.setReservation(reservation);
        }

        updateCustomerInfo(order, request, reservation);

        return orderMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getActiveOrderByTable(String tableId) {
        List<OrderStatus> finishedStatuses = List.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED);

        Order order = orderRepository.findActiveOrderByTableId(tableId, finishedStatuses)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        return orderMapper.toOrderResponse(order);
    }

    public OrderResponse changeTable(String orderId, OrderChangeTableRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }

        if (order.getTable().getId().equals(request.getNewTableId())) {
            return orderMapper.toOrderResponse(order);
        }

        Table newTable = tableRepository.findById(request.getNewTableId())
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

        if (newTable.getStatus() != TableStatus.AVAILABLE) {
            throw new AppException(ErrorCode.TABLE_BOOKING_UNAVAILABLE);
        }

        order.getTable().setStatus(TableStatus.AVAILABLE);
        newTable.setStatus(TableStatus.OCCUPIED);
        order.setTable(newTable);

        return orderMapper.toOrderResponse(order);
    }

    @Transactional
    public OrderResponse checkout(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.ORDER_STATUS_INVALID_FOR_CHECKOUT);
        }

        boolean hasUnservedItems = order.getItems().stream()
                .anyMatch(item -> item.getStatus() != OrderItemStatus.SERVED
                        && item.getStatus() != OrderItemStatus.CANCELLED);

        if (hasUnservedItems) {
            throw new AppException(ErrorCode.ORDER_CHECKOUT_HAS_UNSERVED_ITEMS);
        }

        order.setStatus(OrderStatus.COMPLETED);

        Table table = order.getTable();
        if (table != null) {
            table.setStatus(TableStatus.AVAILABLE);
            tableRepository.save(table);
        }

        orderRepository.save(order);

        return orderMapper.toOrderResponse(order);
    }

    public void cancel(String id, OrderCancelRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new AppException(ErrorCode.ORDER_STATUS_INVALID_FOR_CANCELLATION);
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelReason(request.getCancelReason());

        Table table = order.getTable();
        table.setStatus(TableStatus.AVAILABLE);

        if (order.getReservation() != null) {
            TableReservation reservation = order.getReservation();
            reservation.setStatus(TableReservationStatus.CANCELLED);
            reservation.setCancelReason("Hủy theo Order: " + request.getCancelReason());
        }
    }

    private void updateCustomerInfo(Order order, OrderUpdateInfoRequest request, TableReservation reservation) {
        String defaultName = reservation != null ? reservation.getCustomerName() : order.getCustomerName();
        String defaultPhone = reservation != null ? reservation.getCustomerPhone() : order.getCustomerPhone();

        if (StringUtils.hasText(request.getCustomerName())) {
            order.setCustomerName(request.getCustomerName());
        } else if (defaultName != null) {
            order.setCustomerName(defaultName);
        }

        if (StringUtils.hasText(request.getCustomerPhone())) {
            order.setCustomerPhone(request.getCustomerPhone());
        } else if (defaultPhone != null) {
            order.setCustomerPhone(defaultPhone);
        }
    }
}