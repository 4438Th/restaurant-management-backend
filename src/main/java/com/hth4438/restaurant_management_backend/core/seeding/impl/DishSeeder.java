package com.hth4438.restaurant_management_backend.core.seeding.impl;

import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import com.hth4438.restaurant_management_backend.core.seeding.Seeder;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuCategory;
import com.hth4438.restaurant_management_backend.modules.menu.repository.DishRepository;
import com.hth4438.restaurant_management_backend.modules.menu.repository.MenuCategoryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DishSeeder implements Seeder {
    Faker faker;
    DishRepository dishRepository;
    MenuCategoryRepository categoryRepository;

    @Override
    public int getOrder() {
        return 4;
    }

    @Override
    @Transactional
    public void seed() {
        if (dishRepository.count() > 0) {
            log.info("=> Tất cả món đã tồn tại.");
            return;
        } else {
            List<MenuCategory> categories = categoryRepository.findAll();
            if (categories.isEmpty()) {
                log.warn("=> Không thể seed món vì chưa có danh mục nào trong hệ thống!");
                return;
            }

            int targetCount = 30;
            int createdCount = 0;
            Set<String> generatedNames = new HashSet<>();

            while (createdCount < targetCount) {
                String dishName = faker.food().dish() + " " + faker.options().option("Sốt Tiêu Đen", "Hấp Thủy Nhiệt", "Cháy Tỏi", "Kiểu Cung Đình", "Bỏ Lò Phô Mai");

                if (generatedNames.contains(dishName) || dishRepository.existsByDishName(dishName)) {
                    continue;
                }

                generatedNames.add(dishName);

                MenuCategory randomCategory = faker.options().nextElement(categories);
                String description = "Món ăn đặc sản được chế biến từ: " + faker.food().ingredient() + ", " + faker.food().ingredient() + ". " + faker.restaurant().description();
                long randomPrice = faker.number().numberBetween(45, 450) * 1000L;
                String randomUnit = faker.options().option("Đĩa", "Bát", "Phần", "Nồi", "Ly", "Chai");
                String randomImageUrl = "https://images.unsplash.com/photo-" + faker.random().hex(12) + "?w=500";

                Dish dish = Dish.builder()
                        .dishName(dishName)
                        .description(description)
                        .price(BigDecimal.valueOf(randomPrice))
                        .imageUrl(randomImageUrl)
                        .unit(randomUnit)
                        .type(faker.options().option(DishType.FOOD, DishType.BEVERAGE, DishType.OTHER))
                        .status(faker.options().option(DishStatus.AVAILABLE, DishStatus.ARCHIVED, DishStatus.OUT_OF_STOCK, DishStatus.DISCONTINUED))
                        .category(randomCategory)
                        .build();

                dishRepository.save(dish);
                createdCount++;
            }
            log.info("=> Khởi tạo thành công {} món!", createdCount);
        }
    }
}