package com.hth4438.restaurant_management_backend.modules.reservation.config;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.Duration;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@ConfigurationProperties(prefix = "restaurant.reservation")
public class ReservationProperties {
    Duration mealDuration;
    Duration unconfirmedTimeout;
    Duration unconfirmedSweepInterval;
    Duration noShowSweepInterval;
    Duration minAdvance;
    Duration maxAdvance;
    Duration earlyCheckInWindow;
    Duration lateCheckInWindow;
    Duration preOrderCutoffWindow;
    BigDecimal baseGuestDeposit;
    BigDecimal preOrderDepositRate;
}
