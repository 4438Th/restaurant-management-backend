package com.hth4438.restaurant_management_backend.core.seeding.impl;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import com.hth4438.restaurant_management_backend.core.seeding.Seeder;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile({"dev"})
public class TableSeeder implements Seeder {
    Faker faker;
    TableRepository tableRepository;

    @Override
    public int getOrder() {
        return 2;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void seed() {
        log.info("[TableSeeder] Khởi tạo dữ liệu bàn ăn...");
        try {
            seedTables();
            log.info("[TableSeeder] Hoàn tất khởi tạo dữ liệu!");
        } catch (Exception e) {
            throw new RuntimeException("[TableSeeder] Lỗi khởi tạo dữ liệu!", e);
        }
    }

    private void seedTables() {
        if (tableRepository.count() > 0) {
            log.info("=> Tất cả bàn ăn đã tồn tại sẵn.");
            return;
        }

        List<Table> tablesToSave = new ArrayList<>();
        Set<String> generatedNames = new HashSet<>();

        collectTablesByArea(tablesToSave, TableArea.MAIN_HALL, "H", 15, TableType.STANDARD, generatedNames);
        collectTablesByArea(tablesToSave, TableArea.ROOFTOP, "R", 10, TableType.HIGH_TOP, generatedNames);
        collectTablesByArea(tablesToSave, TableArea.PRIVATE_ROOM, "VIP", 5, TableType.BOOTH_SOFA, generatedNames);
        collectTablesByArea(tablesToSave, TableArea.AIR_CONDITIONED, "A", 5, TableType.ROUND_BANQUET, generatedNames);

        if (!tablesToSave.isEmpty()) {
            tableRepository.saveAll(tablesToSave);
            log.info("=> Khởi tạo thành công {} bàn ăn mới vào sơ đồ hệ thống!", tablesToSave.size());
        }
    }

    private void collectTablesByArea(List<Table> targetList, TableArea area, String prefix, int count, TableType type, Set<String> generatedNames) {
        for (int i = 1; i <= count; i++) {
            String tableName = String.format("%s-%02d", prefix, i);

            if (generatedNames.contains(tableName) || tableRepository.existsByTableName(tableName)) {
                continue;
            }
            generatedNames.add(tableName);

            int capacity = switch (type) {
                case BOOTH_SOFA -> faker.options().option(6, 8, 10, 12);
                case STANDARD -> faker.options().option(2, 4, 4, 6);
                case HIGH_TOP -> faker.options().option(2, 4, 6);
                case ROUND_BANQUET -> faker.options().option(4, 6, 6, 8, 10);
                default -> 4;
            };

            Table table = Table.builder()
                    .tableName(tableName)
                    .capacity(capacity)
                    .type(type)
                    .area(area)
                    .status(faker.options().option(
                            TableStatus.AVAILABLE, TableStatus.AVAILABLE, TableStatus.AVAILABLE,
                            TableStatus.OCCUPIED,
                            TableStatus.MAINTENANCE
                    ))
                    .build();

            targetList.add(table);
            log.info("  -> Khởi tạo bàn: '{}' | Khu vực: [{}] | Sức chứa: {}",
                    table.getTableName(), table.getArea(), table.getCapacity());
        }
    }
}