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
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MenuCategorySeeder implements Seeder {
    Faker faker;
    MenuCategoryRepository categoryRepository;

    @Override
    public int getOrder() {
        return 2;
    }

    static List<String> CATEGORY_PRESETS = List.of(
            "Khai Vị",
            "Hải Sản",
            "Nướng & Lẩu",
            "Đồ ăn kèm",
            "Tráng miệng",
            "Đồ uống",
            "Thức uống có cồn"
    );

    @Override
    @Transactional
    public void seed() {
        List<String> categories = CATEGORY_PRESETS.stream()
                .filter(name -> !categoryRepository.existsByCategoryName(name))
                .toList();
        if (categories.isEmpty()) {
            log.info("=> Tất cả danh mục thực đơn đã tồn tại sẵn.");
            return;
        } else {
            int createdCount = 0;
            for (String categoryName : categories) {
                MenuCategory category = MenuCategory.builder()
                        .categoryName(categoryName)
                        .description("Các lựa chọn tuyệt vời về " + categoryName.toLowerCase() + ". " + faker.restaurant().description())
                        .status(faker.options().option(MenuCategoryStatus.ACTIVE, MenuCategoryStatus.INACTIVE, MenuCategoryStatus.DRAFT))
                        .build();

                categoryRepository.save(category);
                createdCount++;

                log.info("  -> Khởi tạo danh mục: '{}' | Trạng thái: [{}]",
                        category.getCategoryName(), category.getStatus());
            }
            log.info("=> Khởi tạo thành công {} danh mục thực đơn!", createdCount);
        }
    }
}
