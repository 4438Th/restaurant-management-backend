package com.hth4438.restaurant_management_backend.modules.menu.service;

import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import com.hth4438.restaurant_management_backend.modules.menu.mapper.DishMapper;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishRepository;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishSpecification;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishSummaryProjection;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategoryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class DishService {
    DishRepository dishRepository;
    DishMapper dishMapper;
    MenuCategoryRepository categoryRepository;

    public DishResponse create(DishCreateRequest request) {
        if (dishRepository.existsByDishName(request.getDishName()))
            throw new AppException(ErrorCode.DISH_ALREADY_EXISTS);
        var dish = dishMapper.toDish(request);
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            var category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_NOT_FOUND));
            dish.setCategory(category);
        }
        return dishMapper.toDishResponse(dishRepository.save(dish));
    }

    @Transactional(readOnly = true)
    public PageResponse<DishResponse> getAll(int page, int size, String search, String status, String type, String categoryId) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Specification<Dish> spec = Specification.where(DishSpecification.hasStatus(status))
                .and(DishSpecification.hasSearchText(search))
                .and(DishSpecification.hasType(type))
                .and(DishSpecification.hasCategoryId(categoryId));
        Page<Dish> dishPage = dishRepository.findAll(spec, pageable);
        List<DishResponse> responses = dishPage.getContent()
                .stream()
                .map(dishMapper::toDishResponse)
                .toList();
        return PageResponse.of(dishPage, responses);
    }

    public DishResponse update(String id, DishUpdateRequest request) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.DISH_NOT_FOUND));
        dishMapper.updateDish(request, dish);
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            var category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_NOT_FOUND));
            dish.setCategory(category);
        }
        return dishMapper.toDishResponse(dishRepository.saveAndFlush(dish));
    }

    public void delete(String id) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.DISH_NOT_FOUND));
        if (dish.getStatus() == DishStatus.DELETED)
            throw new AppException(ErrorCode.DISH_ALREADY_DELETED);
        dish.setStatus(DishStatus.DELETED);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentModifier = (authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken))
                ? authentication.getName()
                : "ANONYMOUS";
        dish.setDeletedBy(currentModifier);
        dish.setDeletedAt(Instant.now());
        dishRepository.saveAndFlush(dish);
    }

    public void restore(String id) {
        Dish dish = dishRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.DISH_NOT_FOUND));
        if (dish.getDeletedAt() == null) {
            throw new AppException(ErrorCode.DISH_NOT_DELETED);
        }
        dish.setDeletedAt(null);
        dish.setDeletedBy(null);
        dish.setStatus(DishStatus.ARCHIVED);
        dishRepository.saveAndFlush(dish);
    }

    @Transactional(readOnly = true)
    public PageResponse<DishResponse> getTrash(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Dish> trashPage = dishRepository.findTrashWithFilter(search, pageable);
        List<DishResponse> responses = trashPage.getContent()
                .stream()
                .map(dishMapper::toDishResponse)
                .toList();
        return PageResponse.of(trashPage, responses);
    }

    @Transactional(readOnly = true)
    public DishAnalyticsResponse getAnalytics() {
        DishSummaryProjection projection = dishRepository.getDishSummaryAnalytics();
        Map<DishStatus, Long> statusMap = Map.of(
                DishStatus.AVAILABLE, projection.getAvailableCount(),
                DishStatus.ARCHIVED, projection.getArchivedCount(),
                DishStatus.OUT_OF_STOCK, projection.getOutOfStockCount(),
                DishStatus.DISCONTINUED, projection.getDiscontinuedCount(),
                DishStatus.DELETED, projection.getDeletedCount()
        );
        Map<DishType, Long> typeMap = Map.of(
                DishType.FOOD, projection.getFoodCount(),
                DishType.BEVERAGE, projection.getBeverageCount(),
                DishType.OTHER, projection.getOtherCount()
        );
        return DishAnalyticsResponse.builder()
                .totalDishes(projection.getTotalCount())
                .totalByStatus(statusMap)
                .totalByType(typeMap)
                .build();
    }
}
