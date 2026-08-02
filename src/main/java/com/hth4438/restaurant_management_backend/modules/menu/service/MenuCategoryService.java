package com.hth4438.restaurant_management_backend.modules.menu.service;

import com.hth4438.restaurant_management_backend.common.base.BaseServiceImpl;
import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.MenuCategoryStatus;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryFilterRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuCategoryAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuCategoryResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuCategory;
import com.hth4438.restaurant_management_backend.modules.menu.mapper.MenuCategoryMapper;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategoryRepository;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategorySpecification;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategorySummaryProjection;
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

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class MenuCategoryService extends BaseServiceImpl<MenuCategory, MenuCategoryResponse, String> {
    MenuCategoryRepository menuCategoryRepository;
    MenuCategoryMapper menuCategoryMapper;
    EntityManager entityManager;

    @Override
    protected JpaRepository<MenuCategory, String> getRepository() {
        return menuCategoryRepository;
    }

    @Override
    protected JpaSpecificationExecutor<MenuCategory> getSpecExecutor() {
        return menuCategoryRepository;
    }

    @Override
    protected MenuCategoryResponse toDto(MenuCategory entity) {
        return menuCategoryMapper.toMenuCategoryResponse(entity);
    }

    @Override
    protected String getIdFieldName() {
        return "id";
    }

    @Override
    protected String rootIdExtractor(MenuCategory entity) {
        return entity.getId();
    }

    public MenuCategoryResponse create(MenuCategoryCreateRequest request) {
        if (menuCategoryRepository.existsByCategoryName(request.getCategoryName()))
            throw new AppException(ErrorCode.MENU_CATEGORY_NAME_ALREADY_EXISTS);
        MenuCategory menuCategory = menuCategoryMapper.toMenuCategory(request);
        return menuCategoryMapper.toMenuCategoryResponse(menuCategoryRepository.save(menuCategory));
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<MenuCategoryResponse> getAll(MenuCategoryFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        Specification<MenuCategory> spec = Specification.where(MenuCategorySpecification.hasStatus(request.getStatus()))
                .and(MenuCategorySpecification.hasSearchText(request.getSearch()));
        return getOffsetPage(spec, pageable);
    }

    public MenuCategoryResponse update(String id, MenuCategoryUpdateRequest request) {
        MenuCategory menuCategory = menuCategoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_RECORD_NOT_FOUND));
        menuCategoryMapper.updateMenuCategory(request, menuCategory);
        return menuCategoryMapper.toMenuCategoryResponse(menuCategoryRepository.saveAndFlush(menuCategory));
    }

    @Override
    public void delete(String id) {
        MenuCategory menuCategory = menuCategoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_RECORD_NOT_FOUND));

        if (menuCategory.getStatus() == MenuCategoryStatus.DELETED)
            throw new AppException(ErrorCode.MENU_CATEGORY_STATUS_INVALID_FOR_DELETION);

        boolean hasActiveDishes = menuCategory.getDishes().stream()
                .anyMatch(dish -> dish.getStatus() != DishStatus.DELETED);

        if (hasActiveDishes) {
            throw new AppException(ErrorCode.MENU_CATEGORY_DELETE_HAS_DISHES);
        }

        super.delete(id);
    }

    public void restore(String id) {
        MenuCategory menuCategory = menuCategoryRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_RECORD_NOT_FOUND));

        if (menuCategory.getDeletedAt() == null) {
            throw new AppException(ErrorCode.MENU_CATEGORY_STATUS_INVALID_FOR_RESTORATION);
        }

        menuCategory.restoreEntityState();
        menuCategoryRepository.saveAndFlush(menuCategory);
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<MenuCategoryResponse> getTrash(MenuCategoryFilterRequest request) {
        entityManager.unwrap(Session.class).disableFilter("excludeDeletedMenuCategoryFilter");
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Page<MenuCategory> trashPage = menuCategoryRepository.findTrashWithFilter(request.getSearch(), pageable);
        List<MenuCategoryResponse> responses = trashPage.getContent().stream()
                .map(menuCategoryMapper::toMenuCategoryResponse)
                .toList();

        return OffsetPageResponse.of(trashPage, responses);
    }

    @Transactional(readOnly = true)
    public List<MenuCategoryAnalyticsResponse> getAnalytics() {
        List<MenuCategorySummaryProjection> projections = menuCategoryRepository.getMenuCategoryAnalytics();
        return projections.stream()
                .map(p -> MenuCategoryAnalyticsResponse.builder()
                        .categoryId(p.getCategoryId())
                        .categoryName(p.getCategoryName())
                        .totalDishes(p.getTotalDishes())
                        .build())
                .toList();
    }
}