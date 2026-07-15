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
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TableSeeder implements Seeder {
    Faker faker;
    TableRepository tableRepository;

    @Override
    public int getOrder() {
        return 2;
    }

    @Override
    @Transactional
    public void seed() {
        if (tableRepository.count() > 0) {
            log.info("=> Tất cả bàn đã tồn tại.");
            return;
        } else {

            int createdCount = 0;
            Set<String> generatedNames = new HashSet<>();
            createdCount += seedTablesByArea(TableArea.MAIN_HALL, "H", 15, TableType.STANDARD, generatedNames);
            createdCount += seedTablesByArea(TableArea.ROOFTOP, "R", 10, TableType.HIGH_TOP, generatedNames);
            createdCount += seedTablesByArea(TableArea.PRIVATE_ROOM, "VIP", 5, TableType.BOOTH_SOFA, generatedNames);
            createdCount += seedTablesByArea(TableArea.AIR_CONDITIONED, "A", 5, TableType.ROUND_BANQUET, generatedNames);

            log.info("=> Khởi tạo thành công {} bàn!", createdCount);
        }
    }

    private int seedTablesByArea(TableArea area, String prefix, int count, TableType type, Set<String> generatedNames) {
        int seeded = 0;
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
                            TableStatus.AVAILABLE, TableStatus.AVAILABLE,
                            TableStatus.OCCUPIED, TableStatus.RESERVED,
                            TableStatus.MAINTENANCE
                    ))
                    .build();

            tableRepository.save(table);
            seeded++;
        }
        return seeded;
    }
}