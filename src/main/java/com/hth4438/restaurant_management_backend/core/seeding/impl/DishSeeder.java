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
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile({"dev"})
public class DishSeeder implements Seeder {
    Faker faker;
    DishRepository dishRepository;
    MenuCategoryRepository categoryRepository;

    @Override
    public int getOrder() {
        return 3;
    }

    static List<String> imageUrls = List.of(
            "https://res.cloudinary.com/vcifpggb/image/upload/v1786331337/nhcnvppdw5g0akghh3tw.webp",
            "https://res.cloudinary.com/vcifpggb/image/upload/v1786329792/irp2390ekll86diauzob.webp",
            "https://res.cloudinary.com/vcifpggb/image/upload/v1786329905/lpfs5x5rlrfr0iagepyi.jpg",
            "https://res.cloudinary.com/vcifpggb/image/upload/v1786331504/ytcqhg7f02moyos3tx1x.jpg",
            "https://res.cloudinary.com/vcifpggb/image/upload/v1786331548/cxusyhrdroorua1oyfvr.jpg",
            "https://res.cloudinary.com/vcifpggb/image/upload/v1786331581/erhelkzqqckdgm7gvxyu.jpg",
            "https://res.cloudinary.com/vcifpggb/image/upload/v1786331600/vm02aohbkeq2y85zztck.jpg"
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void seed() {
        log.info("[DishSeeder] Khởi tạo dữ liệu món...");
        try {
            seedDishes();
            log.info("[DishSeeder] Hoàn tất khởi tạo!");
        } catch (Exception e) {
            throw new RuntimeException("[DishSeeder] Lỗi khi khởi tạo dữ liệu!", e);
        }
    }

    private void seedDishes() {
        if (dishRepository.count() > 0) {
            log.info("=> Tất cả món đã tồn tại sẵn.");
            return;
        }

        List<MenuCategory> categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            log.warn("=> Không thể khởi tạo món ăn vì chưa có danh mục nào trong hệ thống!");
            return;
        }

        List<Dish> dishesToSave = new ArrayList<>();
        Set<String> generatedNames = new HashSet<>();
        int targetCount = 30;

        while (dishesToSave.size() < targetCount) {
            String dishName = faker.food().dish() + " " + faker.options().option("Sốt Tiêu Đen", "Hấp Thủy Nhiệt", "Cháy Tỏi", "Kiểu Cung Đình", "Bỏ Lò Phô Mai");

            if (generatedNames.contains(dishName) || dishRepository.existsByDishName(dishName)) {
                continue;
            }

            generatedNames.add(dishName);
            MenuCategory randomCategory = faker.options().nextElement(categories);

            String randomImageUrl = faker.options().nextElement(imageUrls);

            Dish dish = Dish.builder()
                    .dishName(dishName)
                    .description("Món ăn đặc sản được chế biến từ: " + faker.food().ingredient() + ", " + faker.food().ingredient() + ". " + faker.restaurant().description())
                    .price(BigDecimal.valueOf(faker.number().numberBetween(45, 450) * 1000L))
                    .imageUrl(randomImageUrl)
                    .unit(faker.options().option("Đĩa", "Bát", "Phần", "Nồi", "Ly", "Chai"))
                    .type(faker.options().option(DishType.FOOD, DishType.BEVERAGE, DishType.OTHER))
                    .status(faker.options().option(
                            DishStatus.AVAILABLE, DishStatus.AVAILABLE, DishStatus.AVAILABLE,
                            DishStatus.AVAILABLE, DishStatus.AVAILABLE, DishStatus.AVAILABLE,
                            DishStatus.AVAILABLE, DishStatus.ARCHIVED, DishStatus.OUT_OF_STOCK,
                            DishStatus.DISCONTINUED
                    ))
                    .category(randomCategory)
                    .build();

            dishesToSave.add(dish);
            log.info("  -> Khởi tạo món: '{}' | Danh mục: [{}]", dish.getDishName(), randomCategory.getCategoryName());
        }
        dishRepository.saveAll(dishesToSave);
        log.info("=> Khởi tạo thành công {} món ăn mới!", dishesToSave.size());
    }
}