package com.hth4438.restaurant_management_backend.modules.reservation.scheduler;

import com.hth4438.restaurant_management_backend.modules.reservation.service.TableReservationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class ReservationScheduler {
    TableReservationService reservationService;
    @Scheduled(fixedDelayString = "${restaurant.reservation.cleanup-interval:1m}")
    public void autoCancelExpiredReservations() {
        try {
            log.trace("Cron Trigger: Quét dọn các lịch đặt bàn quá thời gian xác nhận...");
            reservationService.autoCancelExpiredReservations();
        } catch (Exception e) {
            log.error("Lỗi khi chạy ReservationScheduler autoCancelExpiredReservations: {}", e.getMessage(), e);
        }
    }
}
