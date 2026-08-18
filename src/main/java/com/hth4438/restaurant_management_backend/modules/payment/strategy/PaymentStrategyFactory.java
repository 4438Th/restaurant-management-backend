package com.hth4438.restaurant_management_backend.modules.payment.strategy;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentStrategyFactory {
    Map<PaymentMethod, PaymentStrategy> strategies;
    public PaymentStrategyFactory(List<PaymentStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(PaymentStrategy::getPaymentMethod, Function.identity()));
        log.info("Các phương thức thanh toán đã được đăng ký: {}", strategies.keySet());
    }
    public PaymentStrategy getStrategy(PaymentMethod method) {
//        return Optional.ofNullable(strategies.get(method))
//                .orElseThrow(() -> new AppException(ErrorCode.UNSUPPORTED_PAYMENT_METHOD));
        PaymentStrategy strategy = strategies.get(method);
        if (strategy == null) {
            log.error("Không tìm thấy PaymentStrategy cho phương thức: {}. Các phương thức hiện có: {}",
                    method, strategies.keySet());
            throw new AppException(ErrorCode.UNSUPPORTED_PAYMENT_METHOD);
        }
        return strategy;
    }
}
