package com.hth4438.restaurant_management_backend.core.seeding.impl;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.core.seeding.Seeder;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile({"dev"})
public class TableReservationSeeder implements Seeder {
    Faker faker;
    TableRepository tableRepository;
    TableReservationRepository reservationRepository;

    @Override
    public int getOrder() {
        return 3;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void seed() {
        log.info("[TableReservationSeeder] Khởi tạo dữ liệu lịch đặt bàn...");
        try {
            seedReservations();
            log.info("[TableReservationSeeder] Hoàn tất khởi tạo dữ liệu!");
        } catch (Exception e) {
            throw new RuntimeException("[TableReservationSeeder] Lỗi khởi tạo dữ liệu!", e);
        }
    }

    private void seedReservations() {
        if (reservationRepository.count() > 0) {
            log.info("=> Tất cả lịch đặt bàn đã tồn tại sẵn.");
            return;
        }

        List<Table> tables = tableRepository.findAll();
        if (tables.isEmpty()) {
            log.warn("=> Cảnh báo: Không thể khởi tạo lịch đặt bàn vì hệ thống chưa có bàn ăn nào!");
            return;
        }

        List<TableReservation> reservationsToSave = new ArrayList<>();
        int targetCount = 40;

        for (int i = 0; i < targetCount; i++) {
            Table randomTable = faker.options().nextElement(tables);
            int guestCount = faker.number().numberBetween(1, randomTable.getCapacity() + 1);

            int randomDays = faker.number().numberBetween(-7, 7);
            int randomHours = faker.number().numberBetween(11, 22);
            LocalDateTime reservationTime = LocalDateTime.now()
                    .plusDays(randomDays)
                    .withHour(randomHours)
                    .withMinute(faker.options().option(0, 15, 30, 45))
                    .withSecond(0)
                    .withNano(0);

            TableReservationStatus status;
            String cancelReason = null;

            if (reservationTime.isBefore(LocalDateTime.now())) {
                status = faker.options().option(
                        TableReservationStatus.COMPLETED,
                        TableReservationStatus.ARRIVED,
                        TableReservationStatus.CANCELLED,
                        TableReservationStatus.NO_SHOW
                );
                if (status == TableReservationStatus.CANCELLED) {
                    cancelReason = faker.options().option(
                            "Khách có việc bận đột xuất",
                            "Thay đổi kế hoạch di chuyển",
                            "Thời tiết xấu"
                    );
                }
            } else {
                status = faker.options().option(TableReservationStatus.PENDING, TableReservationStatus.CONFIRMED);
            }

            String note = faker.options().option(
                    "Cần bàn view cửa sổ thoáng mát",
                    "Có trẻ em đi cùng, chuẩn bị ghế trẻ em giúp",
                    "Tiệc kỷ niệm ngày cưới",
                    "Khách ăn chay",
                    null, null, null
            );

            String cleanPhone = faker.phoneNumber().cellPhone().replaceAll("[^0-9]", "");
            if (cleanPhone.length() > 15) {
                cleanPhone = cleanPhone.substring(0, 15);
            }

            TableReservation reservation = TableReservation.builder()
                    .table(randomTable)
                    .customerName(faker.name().fullName())
                    .customerPhone(cleanPhone)
                    .guestCount(guestCount)
                    .reservationTime(reservationTime)
                    .status(status)
                    .note(note)
                    .cancelReason(cancelReason)
                    .build();

            reservationsToSave.add(reservation);
            log.info("  -> Khởi tạo lịch đặt: '{}' | Bàn: [{}] | Số khách: {} | Trạng thái: [{}]",
                    reservation.getCustomerName(), randomTable.getTableName(), reservation.getGuestCount(), reservation.getStatus());
        }

        if (!reservationsToSave.isEmpty()) {
            reservationRepository.saveAll(reservationsToSave);
            log.info("=> Khởi tạo thành công {} lịch đặt bàn mới vào hệ thống!", reservationsToSave.size());
        }
    }
}