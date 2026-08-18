package com.hth4438.restaurant_management_backend.modules.order.service;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import com.hth4438.restaurant_management_backend.modules.menu.service.DishService;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.*;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderItemResponse;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderResponse;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.entity.OrderItem;
import com.hth4438.restaurant_management_backend.modules.order.event.PreOrderCalculatedEvent;
import com.hth4438.restaurant_management_backend.modules.order.mapper.OrderItemMapper;
import com.hth4438.restaurant_management_backend.modules.order.mapper.OrderMapper;
import com.hth4438.restaurant_management_backend.modules.order.mapper.OrderPaymentMapper;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderItemRepository;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderRepository;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderSpecification;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoiceCreateEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCancelRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCreatedEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.service.TableReservationService;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.service.TableService;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class OrderService {

    static List<OrderStatus> FINISHED_STATUSES = List.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED);

    OrderRepository orderRepository;
    OrderMapper orderMapper;
    OrderItemRepository orderItemRepository;
    OrderItemMapper orderItemMapper;
    OrderPaymentMapper orderPaymentMapper;

    TableService tableService;
    DishService dishService;
    TableReservationService reservationService;

    ApplicationEventPublisher eventPublisher;
    EntityManager entityManager;

    @Transactional(readOnly = true)
    public Order getEntityById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(String id) {
        Order order = getEntityById(id);
        return orderMapper.toOrderResponse(order);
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

    public OrderResponse create(OrderCreateRequest request) {
        Table table = tableService.getEntityById(request.getTableId());

        boolean hasActiveOrder = orderRepository.existsByTableIdAndStatusNotIn(table.getId(), FINISHED_STATUSES);
        if (hasActiveOrder) {
            throw new AppException(ErrorCode.ORDER_ACTIVE_EXISTS_FOR_TABLE);
        }

        if (table.getStatus() != TableStatus.AVAILABLE) {
            throw new AppException(ErrorCode.TABLE_BOOKING_UNAVAILABLE);
        }

        Order order = orderMapper.toOrder(request);
        order.setTable(table);
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalAmount(BigDecimal.ZERO);

        if (StringUtils.hasText(request.getReservationId())) {
            TableReservation reservation = reservationService.getEntityById(request.getReservationId());
            order.setReservation(reservation);

            if (!StringUtils.hasText(order.getCustomerName())) {
                order.setCustomerName(reservation.getCustomerName());
            }
            if (!StringUtils.hasText(order.getCustomerPhone())) {
                order.setCustomerPhone(reservation.getCustomerPhone());
            }
        }

        Order savedOrder = orderRepository.save(order);

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            addItemsToOrder(savedOrder.getId(), request.getItems());
        }

        tableService.updateStatus(table.getId(), TableStatus.OCCUPIED);

        return getById(savedOrder.getId());
    }

    public OrderResponse updateOrderInfo(String id, OrderUpdateInfoRequest request) {
        Order order = getEntityById(id);

        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }

        TableReservation reservation = null;
        if (StringUtils.hasText(request.getReservationId())) {
            reservation = reservationService.getEntityById(request.getReservationId());
            order.setReservation(reservation);
        }

        updateCustomerInfo(order, request, reservation);

        return orderMapper.toOrderResponse(order);
    }

    public List<OrderItemResponse> addItemsToOrder(String orderId, List<OrderItemCreateRequest> requests) {
        Order order = getEntityById(orderId);

        validateOrderModifiable(order);

        List<OrderItem> newItems = new ArrayList<>();

        for (OrderItemCreateRequest itemReq : requests) {
            Dish dish = dishService.getEntityById(itemReq.getDishId());

            OrderItem orderItem = orderItemMapper.toOrderItem(itemReq);
            orderItem.setDish(dish);
            orderItem.setPrice(dish.getPrice());
            orderItem.setStatus(OrderItemStatus.PENDING);

            order.addItem(orderItem);
            newItems.add(orderItem);
        }

        orderRepository.save(order);

        return newItems.stream()
                .map(orderItemMapper::toOrderItemResponse)
                .toList();
    }

    public OrderItemResponse updateItem(String itemId, OrderItemUpdateRequest request) {
        OrderItem item = getOrderItemById(itemId);
        Order order = item.getOrder();

        validateOrderModifiable(order);

        if (item.getStatus() != OrderItemStatus.PENDING) {
            throw new AppException(ErrorCode.ORDER_ITEM_STATUS_INVALID_FOR_UPDATE);
        }

        if (item.getQuantity().equals(request.getQuantity())) {
            order.updateItemQuantity(item, request.getQuantity());
            orderRepository.save(order);
        }

        if (request.getNote() != null) {
            item.setNote(request.getNote());
        }

        return orderItemMapper.toOrderItemResponse(orderItemRepository.save(item));
    }

    public void removeItem(String itemId) {
        OrderItem item = getOrderItemById(itemId);
        Order order = item.getOrder();

        validateOrderModifiable(order);

        if (item.getStatus() != OrderItemStatus.PENDING) {
            throw new AppException(ErrorCode.ORDER_ITEM_CANNOT_BE_DELETED);
        }

        order.removeItem(item);
        orderRepository.save(order);
    }

    public OrderResponse sendItemsToPreparation(String orderId, List<String> itemIds) {
        Order order = getEntityById(orderId);
        validateOrderModifiable(order);

        List<String> targetIds = itemIds.stream()
                .map(Object::toString)
                .toList();

        List<String> existingItemIds = order.getItems().stream()
                .map(item -> String.valueOf(item.getId()))
                .toList();

        List<String> notFoundIds = targetIds.stream()
                .filter(id -> !existingItemIds.contains(id))
                .toList();

        if (!notFoundIds.isEmpty()) {
            throw new AppException(ErrorCode.ORDER_ITEM_RECORD_NOT_FOUND);
        }

        boolean hasItemSent = false;
        for (OrderItem item : order.getItems()) {
            String itemIdStr = String.valueOf(item.getId());

            if (targetIds.contains(itemIdStr)) {
                // Nếu muốn báo lỗi khắt khe khi gửi 1 món ĐÃ chế biến rồi thì throw Exception ở đây
                if (item.getStatus() == OrderItemStatus.PENDING) {
                    item.setStatus(OrderItemStatus.PREPARING);
                    hasItemSent = true;
                }
            }
        }

        if (hasItemSent && order.getStatus() == OrderStatus.DRAFT) {
            order.setStatus(OrderStatus.PROCESSING);
        }

        Order savedOrder = orderRepository.save(order);
        return orderMapper.toOrderResponse(savedOrder);
    }

    public OrderResponse checkout(String id) {
        Order order = getEntityById(id);

        if (!order.isModifiable()) {
            throw new AppException(ErrorCode.ORDER_STATUS_INVALID_FOR_CHECKOUT);
        }

        if (!order.isAllItemsServedOrCancelled()) {
            throw new AppException(ErrorCode.ORDER_CHECKOUT_HAS_UNSERVED_ITEMS);
        }

        order.setStatus(OrderStatus.PENDING_PAYMENT);

        InvoiceCreateEvent baseEvent = orderPaymentMapper.toInvoiceCreateEvent(order);
        InvoiceCreateEvent invoiceEvent = baseEvent.toBuilder()
                .note("Thanh toán đơn hàng #" + order.getId())
                .build();
        eventPublisher.publishEvent(invoiceEvent);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    public void completeOrderAfterPayment(String orderId) {
        Order order = getEntityById(orderId);

        order.setStatus(OrderStatus.COMPLETED);
        orderRepository.save(order);

        if (order.getTable() != null) {
            tableService.updateStatus(order.getTable().getId(), TableStatus.AVAILABLE);
        }

        if (order.getReservation() != null) {
            reservationService.complete(order.getReservation().getId());
        }
    }

    public void cancel(String id, OrderCancelRequest request) {
        Order order = getEntityById(id);

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new AppException(ErrorCode.ORDER_STATUS_INVALID_FOR_CANCELLATION);
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelReason(request.getCancelReason());

        if (order.getTable() != null) {
            tableService.updateStatus(order.getTable().getId(), TableStatus.AVAILABLE);
        }

        if (order.getReservation() != null) {
            reservationService.cancel(
                    order.getReservation().getId(),
                    new TableReservationCancelRequest("Hủy theo Order: " + request.getCancelReason())
            );
        }
    }

    public void createPreOrderFromReservation(
            ReservationCreatedEvent.ReservationPayload reservationPayload,
            List<ReservationCreatedEvent.PreOrderItemPayload> preOrderItems) {
        Table tableProxy = entityManager.getReference(Table.class, reservationPayload.tableId());
        TableReservation reservationProxy = entityManager.getReference(TableReservation.class, reservationPayload.id());

        Order preOrder = Order.builder()
                .table(tableProxy)
                .reservation(reservationProxy)
                .customerName(reservationPayload.customerName())
                .customerPhone(reservationPayload.customerPhone())
                .status(OrderStatus.PRE_ORDER)
                .totalAmount(BigDecimal.ZERO)
                .depositAmount(BigDecimal.ZERO)
                .build();

        Order savedOrder = orderRepository.save(preOrder);

        List<OrderItemCreateRequest> orderItems = preOrderItems.stream()
                .map(payload -> OrderItemCreateRequest.builder()
                        .dishId(payload.dishId())
                        .quantity(payload.quantity())
                        .note(payload.note())
                        .build())
                .toList();

        addItemsToOrder(savedOrder.getId(), orderItems);

        Order updatedOrder = getEntityById(savedOrder.getId());

        eventPublisher.publishEvent(new PreOrderCalculatedEvent(
                reservationPayload.id(),
                updatedOrder.getTotalAmount()
        ));
    }

    public void activateOrderOnCheckIn(TableReservation reservation) {
        Order order = orderRepository.findByReservationId(reservation.getId())
                .orElseGet(() -> createDefaultDraftOrder(reservation));

        if (order.getStatus() == OrderStatus.PRE_ORDER) {
            order.setStatus(OrderStatus.DRAFT);
            order.setDepositAmount(reservation.getDepositAmount());
        }
        List<String> pendingItemIds = order.getItems().stream()
                .filter(item -> item.getStatus() == OrderItemStatus.PENDING)
                .map(item -> String.valueOf(item.getId()))
                .toList();

        if (!pendingItemIds.isEmpty()) {
            sendItemsToPreparation(String.valueOf(order.getId()), pendingItemIds);
        } else {
            orderRepository.save(order);
        }
    }

    private void validateOrderModifiable(Order order) {
        if (!order.isModifiable()) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }
    }

    private Order createDefaultDraftOrder(TableReservation reservation) {
        Order newOrder = Order.builder()
                .table(reservation.getTable())
                .reservation(reservation)
                .customerName(reservation.getCustomerName())
                .customerPhone(reservation.getCustomerPhone())
                .status(OrderStatus.DRAFT)
                .totalAmount(BigDecimal.ZERO)
                .depositAmount(reservation.getDepositAmount())
                .build();

        return orderRepository.save(newOrder);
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

    private OrderItem getOrderItemById(String itemId) {
        return orderItemRepository.findById(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_ITEM_RECORD_NOT_FOUND));
    }
}