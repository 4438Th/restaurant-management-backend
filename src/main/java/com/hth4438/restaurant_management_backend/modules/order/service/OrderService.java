package com.hth4438.restaurant_management_backend.modules.order.service;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderCancelRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderUpdateInfoRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderResponse;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.mapper.OrderMapper;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderRepository;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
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

        // 1. KIỂM TRA TRẠNG THÁI BÀN
        // Bàn phải là AVAILABLE, hoặc nếu là RESERVED thì phải có reservationId hợp lệ đi kèm
        boolean isReservedTable = (table.getStatus() == TableStatus.RESERVED && StringUtils.hasText(request.getReservationId()));

        if (table.getStatus() != TableStatus.AVAILABLE && !isReservedTable) {
            throw new AppException(ErrorCode.TABLE_BOOKING_UNAVAILABLE);
        }

        Order order = orderMapper.toOrder(request);
        order.setTable(table);
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalAmount(BigDecimal.ZERO);

        // 2. XỬ LÝ LẤY THÔNG TIN TỪ RESERVATION (NẾU CÓ)
        if (StringUtils.hasText(request.getReservationId())) {
            TableReservation reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

            order.setReservation(reservation);

            // Tự động gán thông tin khách từ Đặt bàn nếu không truyền đè
            if (!StringUtils.hasText(order.getCustomerName())) {
                order.setCustomerName(reservation.getCustomerName());
            }
            if (!StringUtils.hasText(order.getCustomerPhone())) {
                order.setCustomerPhone(reservation.getCustomerPhone());
            }

            // Đánh dấu đơn đặt bàn đã hoàn tất (khách đã nhận bàn)
            reservation.setStatus(TableReservationStatus.ARRIVED);
        }

        Order savedOrder = orderRepository.save(order);

        // 3. TẠO CÁC MÓN ĂN (NẾU CÓ)
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            orderItemService.createBatch(savedOrder.getId(), request.getItems());
        }

        // 4. ĐỔI TRẠNG THÁI BÀN SANG DANG PHỤC VỤ (OCCUPIED)
        table.setStatus(TableStatus.OCCUPIED);

        return getById(savedOrder.getId());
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

        // 1. Đổi bàn
        if (StringUtils.hasText(request.getTableId()) && !request.getTableId().equals(order.getTable().getId())) {
            Table newTable = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

            if (newTable.getStatus() != TableStatus.AVAILABLE) {
                throw new AppException(ErrorCode.TABLE_BOOKING_UNAVAILABLE);
            }

            Table oldTable = order.getTable();
            oldTable.setStatus(TableStatus.AVAILABLE);

            newTable.setStatus(TableStatus.OCCUPIED);
            order.setTable(newTable);
        }

        // 2. Liên kết Reservation bổ sung
        if (StringUtils.hasText(request.getReservationId())) {
            TableReservation reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

            order.setReservation(reservation);

            if (!StringUtils.hasText(request.getCustomerName())) {
                order.setCustomerName(reservation.getCustomerName());
            }
            if (!StringUtils.hasText(request.getCustomerPhone())) {
                order.setCustomerPhone(reservation.getCustomerPhone());
            }
        }

        // 3. Thông tin khách
        if (StringUtils.hasText(request.getCustomerName())) {
            order.setCustomerName(request.getCustomerName());
        }
        if (StringUtils.hasText(request.getCustomerPhone())) {
            order.setCustomerPhone(request.getCustomerPhone());
        }

        // 4. Lý do hủy / Ghi chú
        if (StringUtils.hasText(request.getCancelReason())) {
            order.setCancelReason(request.getCancelReason());
        }

        return orderMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getActiveOrderByTable(String tableId) {
        List<OrderStatus> finishedStatuses = List.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED);

        Order order = orderRepository.findActiveOrderByTableId(tableId, finishedStatuses)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        return orderMapper.toOrderResponse(order);
    }

    public OrderResponse checkout(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new AppException(ErrorCode.ORDER_STATUS_INVALID_FOR_CHECKOUT);
        }

        order.setStatus(OrderStatus.COMPLETED);

        Table table = order.getTable();
        table.setStatus(TableStatus.AVAILABLE);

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
    }
}