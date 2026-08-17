package com.hth4438.restaurant_management_backend.modules.order.service;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.KitchenItemFilterRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderItemResponse;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.entity.OrderItem;
import com.hth4438.restaurant_management_backend.modules.order.mapper.OrderItemMapper;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderItemRepository;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderItemSpecification;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class OrderItemService {

    OrderItemRepository orderItemRepository;
    OrderItemMapper orderItemMapper;

    @Transactional(readOnly = true)
    public OffsetPageResponse<OrderItemResponse> getKitchenItems(KitchenItemFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        LocalDateTime fromDate = request.getFromDate() != null
                ? request.getFromDate()
                : LocalDate.now().atStartOfDay();

        LocalDateTime toDate = request.getToDate() != null
                ? request.getToDate()
                : LocalDate.now().atTime(LocalTime.MAX);

        Specification<OrderItem> statusSpec = (request.getStatus() != null)
                ? OrderItemSpecification.hasStatus(request.getStatus())
                : OrderItemSpecification.hasStatus(OrderItemStatus.PREPARING);

        Specification<OrderItem> activeOrderSpec = (root, query, cb) ->
                cb.not(root.get("order").get("status").in(OrderStatus.COMPLETED, OrderStatus.CANCELLED));

        Specification<OrderItem> spec = Specification.where(statusSpec)
                .and(activeOrderSpec)
                .and(OrderItemSpecification.hasTableId(request.getTableId()))
                .and(OrderItemSpecification.hasOrderId(request.getOrderId()))
                .and(OrderItemSpecification.hasSearchText(request.getSearch()))
                .and(OrderItemSpecification.createdBetween(fromDate, toDate));

        return PageUtils.toOffsetPage(orderItemRepository, spec, pageable, orderItemMapper::toOrderItemResponse);
    }

    @Transactional(readOnly = true)
    public OrderItem getEntityById(String itemId) {
        return orderItemRepository.findById(itemId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_ITEM_RECORD_NOT_FOUND));
    }

    public OrderItemResponse updateStatus(String itemId, OrderItemStatus newStatus) {
        OrderItem item = getEntityById(itemId);
        Order order = item.getOrder();

        validateOrderModifiable(order);

        if (newStatus == OrderItemStatus.CANCELLED && item.getStatus() != OrderItemStatus.CANCELLED) {
            BigDecimal itemPrice = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            BigDecimal currentTotal = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;

            BigDecimal newTotal = currentTotal.subtract(itemPrice);
            order.setTotalAmount(newTotal.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newTotal);

            item.setPrice(BigDecimal.ZERO);
        }

        item.setStatus(newStatus);
        return orderItemMapper.toOrderItemResponse(orderItemRepository.save(item));
    }

    private void validateOrderModifiable(Order order) {
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_UPDATED);
        }
    }
}