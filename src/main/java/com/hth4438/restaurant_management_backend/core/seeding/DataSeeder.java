package com.hth4438.restaurant_management_backend.core.seeding;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

import java.util.Comparator;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile({"prod","dev"})
public class DataSeeder implements CommandLineRunner {
    List<Seeder> seeders;

    @Override
    public void run(String... args) {
        log.info("[DataSeeder] Khởi tạo dữ liệu hệ thống...");

        seeders.stream()
                .sorted(Comparator.comparingInt(Seeder::getOrder))
                .forEach(seeder -> {
                    log.info("Khởi chạy: {}", ClassUtils.getUserClass(seeder).getSimpleName());
                    seeder.seed();
                });

        log.info("[DataSeeder] Hoàn tất khởi tạo dữ liệu hệ thống!");
    }
}
