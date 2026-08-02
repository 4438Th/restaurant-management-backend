package com.hth4438.restaurant_management_backend.modules.menu.service;

import com.hth4438.restaurant_management_backend.common.base.BaseServiceImpl;
import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishFilterRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import com.hth4438.restaurant_management_backend.modules.menu.mapper.DishMapper;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishRepository;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishSpecification;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishSummaryProjection;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategoryRepository;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class DishService extends BaseServiceImpl<Dish, DishResponse, String> {
    DishRepository dishRepository;
    DishMapper dishMapper;
    MenuCategoryRepository categoryRepository;
    EntityManager entityManager;

    @Override
    protected JpaRepository<Dish, String> getRepository() {
        return dishRepository;
    }

    @Override
    protected JpaSpecificationExecutor<Dish> getSpecExecutor() {
        return dishRepository;
    }

    @Override
    protected DishResponse toDto(Dish entity) {
        return dishMapper.toDishResponse(entity);
    }

    @Override
    protected String getIdFieldName() {
        return "id";
    }

    @Override
    protected String rootIdExtractor(Dish entity) {
        return entity.getId();
    }

    public DishResponse create(DishCreateRequest request) {
        if (dishRepository.existsByDishName(request.getDishName()))
            throw new AppException(ErrorCode.DISH_NAME_ALREADY_EXISTS);
        var dish = dishMapper.toDish(request);
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            var category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_RECORD_NOT_FOUND));
            dish.setCategory(category);
        }
        return dishMapper.toDishResponse(dishRepository.save(dish));
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<DishResponse> getAll(DishFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        Specification<Dish> spec = Specification.where(DishSpecification.hasStatus(request.getStatus()))
                .and(DishSpecification.hasSearchText(request.getSearch()))
                .and(DishSpecification.hasType(request.getType()))
                .and(DishSpecification.hasCategoryId(request.getCategoryId()));
        return getOffsetPage(spec, pageable);
    }

    public DishResponse update(String id, DishUpdateRequest request) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.DISH_RECORD_NOT_FOUND));
        dishMapper.updateDish(request, dish);
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            var category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_RECORD_NOT_FOUND));
            dish.setCategory(category);
        }
        return dishMapper.toDishResponse(dishRepository.saveAndFlush(dish));
    }

    @Override
    public void delete(String id) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.DISH_RECORD_NOT_FOUND));
        if (dish.getStatus() == DishStatus.DELETED)
            throw new AppException(ErrorCode.DISH_STATUS_INVALID_FOR_DELETION);
        super.delete(id);
    }

    public void restore(String id) {
        Dish dish = dishRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.DISH_RECORD_NOT_FOUND));

        if (dish.getDeletedAt() == null) {
            throw new AppException(ErrorCode.DISH_STATUS_INVALID_FOR_RESTORATION);
        }
        dish.restoreEntityState();
        dishRepository.saveAndFlush(dish);
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<DishResponse> getTrash(DishFilterRequest request) {
        entityManager.unwrap(Session.class).disableFilter("excludeDeletedDishFilter");
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        Page<Dish> trashPage = dishRepository.findTrashWithFilter(request.getSearch(), pageable);
        List<DishResponse> responses = trashPage.getContent()
                .stream()
                .map(dishMapper::toDishResponse)
                .toList();
        return OffsetPageResponse.of(trashPage, responses);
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
