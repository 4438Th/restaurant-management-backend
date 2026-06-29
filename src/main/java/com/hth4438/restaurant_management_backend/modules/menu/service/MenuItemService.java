package com.hth4438.restaurant_management_backend.modules.menu.service;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuItemStatus;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuItemUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuItemResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuItem;
import com.hth4438.restaurant_management_backend.modules.menu.mapper.MenuItemMapper;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategoryRepository;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuItemRepository;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuItemSpecification;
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

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class MenuItemService {
    MenuItemRepository menuItemRepository;
    MenuItemMapper menuItemMapper;
    MenuCategoryRepository categoryRepository;

    public MenuItemResponse create(MenuItemCreateRequest request) {
        if (menuItemRepository.existsByItemName(request.getItemName()))
            throw new AppException(ErrorCode.MENU_ITEM_ALREADY_EXISTS);
        var menuItem = menuItemMapper.toMenuItem(request);
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            var category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_NOT_FOUND));
            menuItem.setCategory(category);
        }
        return menuItemMapper.toMenuItemResponse(menuItemRepository.save(menuItem));
    }

    @Transactional(readOnly = true)
    public PageResponse<MenuItemResponse> getAll(int page, int size, String search, String status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Specification<MenuItem> spec = Specification.where(MenuItemSpecification.hasStatus(status))
                .and(MenuItemSpecification.hasSearchText(search));
        Page<MenuItem> menuItemPage = menuItemRepository.findAll(spec, pageable);
        List<MenuItemResponse> menuItemResponses = menuItemPage.getContent()
                .stream()
                .map(menuItemMapper::toMenuItemResponse)
                .toList();
        return PageResponse.of(menuItemPage, menuItemResponses);
    }

    public MenuItemResponse update(String id, MenuItemUpdateRequest request) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));
        menuItemMapper.updateMenuItem(request, menuItem);
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            var category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.MENU_CATEGORY_NOT_FOUND));
            menuItem.setCategory(category);
        }
        menuItem.setUpdatedAt(Instant.now());
        return menuItemMapper.toMenuItemResponse(menuItemRepository.saveAndFlush(menuItem));
    }

    public void delete(String id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));
        if (menuItem.getStatus() == MenuItemStatus.DELETED)
            throw new AppException(ErrorCode.MENU_ITEM_ALREADY_DELETED);
        menuItem.setStatus(MenuItemStatus.DELETED);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentModifier = (authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken))
                ? authentication.getName()
                : "ANONYMOUS";
        menuItem.setDeletedBy(currentModifier);
        menuItem.setDeletedAt(Instant.now());
        menuItemRepository.saveAndFlush(menuItem);
    }

    public void restore(String id) {
        MenuItem menuItem = menuItemRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.MENU_ITEM_NOT_FOUND));
        if (menuItem.getDeletedAt() == null) {
            throw new AppException(ErrorCode.MENU_ITEM_NOT_DELETED);
        }
        menuItem.setDeletedAt(null);
        menuItem.setDeletedBy(null);
        menuItem.setStatus(MenuItemStatus.ARCHIVED);
        menuItemRepository.saveAndFlush(menuItem);
    }

    @Transactional(readOnly = true)
    public PageResponse<MenuItemResponse> getTrash(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<MenuItem> trashPage = menuItemRepository.findTrashWithFilter(search, pageable);
        List<MenuItemResponse> MenuItemResponses = trashPage.getContent()
                .stream()
                .map(menuItemMapper::toMenuItemResponse)
                .toList();
        return PageResponse.of(trashPage, MenuItemResponses);
    }
}
