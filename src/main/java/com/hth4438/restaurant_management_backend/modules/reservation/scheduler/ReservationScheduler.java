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
    @Scheduled(fixedDelayString = "${restaurant.reservation.unconfirmed-sweep-interval:1m}")
    public void sweepUnconfirmedReservations() {
        try {
            log.trace("Cron Trigger: Dọn dẹp các đơn đặt bàn chưa xác nhận quá hạn...");
            reservationService.autoCancelUnconfirmedReservations();
        } catch (Exception e) {
            log.error("Lỗi khi dọn dẹp đơn quá hạn xác nhận: {}", e.getMessage(), e);
        }
    }
    @Scheduled(fixedDelayString = "${restaurant.reservation.no-show-sweep-interval:5m}")
    public void sweepNoShowReservations() {
        try {
            log.trace("Cron Trigger: Dọn dẹp các đơn đặt bàn đã xác nhận nhưng quá giờ check-in...");
            reservationService.autoMarkNoShowReservations();
        } catch (Exception e) {
            log.error("Lỗi khi dọn dẹp đơn quá hạn check-in: {}", e.getMessage(), e);
        }
    }
}
