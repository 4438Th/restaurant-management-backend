package com.hth4438.restaurant_management_backend.modules.order.service;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishRepository;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.KitchenItemFilterRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderItemResponse;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.entity.OrderItem;
import com.hth4438.restaurant_management_backend.modules.order.mapper.OrderItemMapper;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderItemRepository;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderItemSpecification;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderRepository;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class OrderItemService {

    OrderItemRepository orderItemRepository;
    OrderRepository orderRepository;
    DishRepository dishRepository;
    OrderItemMapper orderItemMapper;

    public List<OrderItemResponse> createBatch(String orderId, List<OrderItemCreateRequest> requests) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RECORD_NOT_FOUND));

        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }

        List<OrderItem> newItems = new ArrayList<>();
        BigDecimal additionalTotal = BigDecimal.ZERO;

        for (OrderItemCreateRequest itemReq : requests) {
            Dish dish = dishRepository.findById(itemReq.getDishId())
                    .orElseThrow(() -> new AppException(ErrorCode.DISH_RECORD_NOT_FOUND));

            OrderItem orderItem = orderItemMapper.toOrderItem(itemReq);
            orderItem.setDish(dish);
            orderItem.setPrice(dish.getPrice());
            orderItem.setStatus(OrderItemStatus.PENDING);

            order.addItem(orderItem);

            BigDecimal itemTotal = dish.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            additionalTotal = additionalTotal.add(itemTotal);

            newItems.add(orderItem);
        }

        BigDecimal currentTotal = Optional.ofNullable(order.getTotalAmount()).orElse(BigDecimal.ZERO);
        order.setTotalAmount(currentTotal.add(additionalTotal));

        List<OrderItem> savedItems = orderItemRepository.saveAll(newItems);

        return savedItems.stream()
                .map(orderItemMapper::toOrderItemResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<OrderItemResponse> getKitchenItems(KitchenItemFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<OrderItem> statusSpec = (request.getStatus() != null)
                ? OrderItemSpecification.hasStatus(request.getStatus())
                : OrderItemSpecification.hasStatusIn(List.of(OrderItemStatus.PENDING, OrderItemStatus.PREPARING));

        Specification<OrderItem> spec = Specification.where(statusSpec)
                .and(OrderItemSpecification.hasTableId(request.getTableId()))
                .and(OrderItemSpecification.hasOrderId(request.getOrderId()))
                .and(OrderItemSpecification.hasSearchText(request.getSearch()))
                .and(OrderItemSpecification.createdBetween(request.getFromDate(), request.getToDate()));

        return PageUtils.toOffsetPage(orderItemRepository, spec, pageable, orderItemMapper::toOrderItemResponse);
    }

    public OrderItemResponse updateItem(String itemId, OrderItemUpdateRequest request) {
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_ITEM_RECORD_NOT_FOUND));

        Order order = item.getOrder();

        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }

        if (item.getStatus() != OrderItemStatus.PENDING) {
            throw new AppException(ErrorCode.ORDER_ITEM_STATUS_INVALID_FOR_UPDATE);
        }

        int oldQuantity = item.getQuantity();
        item.setQuantity(request.getQuantity());
        if (request.getNote() != null) {
            item.setNote(request.getNote());
        }

        order.updateTotalAmount(item.getPrice(), oldQuantity, request.getQuantity());

        return orderItemMapper.toOrderItemResponse(item);
    }

    public OrderItemResponse updateStatus(String itemId, OrderItemStatus newStatus) {
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_ITEM_RECORD_NOT_FOUND));

        OrderItemStatus oldStatus = item.getStatus();

        if (oldStatus != newStatus) {
            Order order = item.getOrder();
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal currentTotal = Optional.ofNullable(order.getTotalAmount()).orElse(BigDecimal.ZERO);

            if (newStatus == OrderItemStatus.CANCELLED) {
                order.setTotalAmount(currentTotal.subtract(itemTotal));
            } else if (oldStatus == OrderItemStatus.CANCELLED) {
                order.setTotalAmount(currentTotal.add(itemTotal));
            }
        }

        item.setStatus(newStatus);

        return orderItemMapper.toOrderItemResponse(item);
    }

    public void removeItem(String itemId) {
        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_ITEM_RECORD_NOT_FOUND));

        Order order = item.getOrder();
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }

        if (item.getStatus() != OrderItemStatus.CANCELLED) {
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal currentTotal = Optional.ofNullable(order.getTotalAmount()).orElse(BigDecimal.ZERO);
            order.setTotalAmount(currentTotal.subtract(itemTotal));
        }

        order.removeItem(item);
        orderItemRepository.delete(item);
    }
}