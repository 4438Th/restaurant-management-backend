package com.hth4438.restaurant_management_backend.core.seeding.impl;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuCategoryStatus;
import com.hth4438.restaurant_management_backend.core.seeding.Seeder;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuCategory;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategoryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile({"dev"})
public class MenuCategorySeeder implements Seeder {
    Faker faker;
    MenuCategoryRepository categoryRepository;

    @Override
    public int getOrder() {
        return 2;
    }

    static List<String> CATEGORY_PRESETS = List.of(
            "Khai vị",
            "Món chính",
            "Hải sản",
            "Thịt & Gia cầm",
            "Lẩu & Nướng",
            "Món rau & Đồ ăn kèm",
            "Tráng miệng",
            "Đồ uống",
            "Đồ uống có cồn"
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void seed() {
        log.info("[MenuCategorySeeder] Khởi tạo dữ liệu danh mục thực đơn...");
        try {
            seedMenuCategories();
            log.info("[MenuCategorySeeder] Hoàn tất khởi tạo!");
        } catch (Exception e) {
            throw new RuntimeException("[MenuCategorySeeder] Lỗi khởi tạo dữ liệu!", e);
        }
    }

    private void seedMenuCategories() {
        if (categoryRepository.count() > 0) {
            log.info("=> Tất cả danh mục thực đơn đã tồn tại sẵn.");
            return;
        }
        List<MenuCategory> categoriesToSave = new ArrayList<>();

        CATEGORY_PRESETS.forEach(categoryName -> {
            MenuCategory category = prepareCategoryIfNotExist(categoryName);
            if (category != null) {
                categoriesToSave.add(category);
            }
        });
        categoryRepository.saveAll(categoriesToSave);
        log.info("=> Khởi tạo thành công {} danh mục thực đơn!", categoriesToSave.size());
    }

    private MenuCategory prepareCategoryIfNotExist(String categoryName) {
        if (categoryRepository.existsByCategoryName(categoryName)) {
            return null;
        }
        MenuCategory category = MenuCategory.builder()
                .categoryName(categoryName)
                .description("Các lựa chọn tuyệt vời về " + categoryName.toLowerCase() + ". " + faker.restaurant().description())
                .status(faker.options().option(MenuCategoryStatus.ACTIVE, MenuCategoryStatus.INACTIVE, MenuCategoryStatus.DRAFT))
                .build();

        log.info("  -> Khởi tạo danh mục: '{}' | Trạng thái: [{}]", category.getCategoryName(), category.getStatus());
        return category;
    }
}