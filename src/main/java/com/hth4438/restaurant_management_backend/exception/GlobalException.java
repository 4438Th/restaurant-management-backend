package com.hth4438.restaurant_management_backend.exception;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import jakarta.validation.ConstraintViolation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;
import java.util.Objects;

@ControllerAdvice
@Slf4j
public class GlobalException {
    @ExceptionHandler(value = Exception.class)
    ResponseEntity<ApiResponse> handlingUncategorizedException(RuntimeException exception) {
        log.error("Uncategorized Exception!", exception);
        return ResponseEntity
                .status(ErrorCode.SYSTEM_UNCATEGORIZED_ERROR.getStatusCode())
                .body(ApiResponse.builder()
                        .code(ErrorCode.SYSTEM_UNCATEGORIZED_ERROR.getCode())
                        .message(ErrorCode.SYSTEM_UNCATEGORIZED_ERROR.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse> handlingAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());
    }

    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> handlingHttpMessageNotReadableException(HttpMessageNotReadableException exception) {
        ErrorCode errorCode = ErrorCode.SYSTEM_PAYLOAD_INVALID;

        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(value = AuthorizationDeniedException.class)
    ResponseEntity<ApiResponse> handlingAccessDeniedException(AuthorizationDeniedException exception) {
        return ResponseEntity
                .status(ErrorCode.AUTH_ACCESS_UNAUTHORIZED.getStatusCode())
                .body(ApiResponse.builder()
                        .code(ErrorCode.AUTH_ACCESS_UNAUTHORIZED.getCode())
                        .message(ErrorCode.AUTH_ACCESS_UNAUTHORIZED.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse> handlingValidation(MethodArgumentNotValidException exception) {
        java.util.List<Map<String, String>> errorDetails = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> {
                    String enumKey = fieldError.getDefaultMessage();
                    ErrorCode errorCode = ErrorCode.SYSTEM_KEY_INVALID;
                    Map<String, Object> attributes = null;
                    try {
                        errorCode = ErrorCode.valueOf(enumKey);
                        var constraintViolation = fieldError.unwrap(ConstraintViolation.class);
                        attributes = constraintViolation.getConstraintDescriptor().getAttributes();
                    } catch (Exception e) {
                        log.warn("Validation EnumKey [{}] not found in ErrorCode, fallback to default.", enumKey);
                    }
                    String finalMessage = Objects.nonNull(attributes)
                            ? mapAttribute(errorCode.getMessage(), attributes)
                            : (enumKey != null ? enumKey : "Invalid value");
                    return Map.of(
                            "field", fieldError.getField(),
                            "message", finalMessage
                    );
                })
                .collect(java.util.stream.Collectors.toList());
        ErrorCode mainErrorCode = ErrorCode.SYSTEM_PAYLOAD_INVALID;

        return ResponseEntity
                .status(mainErrorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(mainErrorCode.getCode())
                        .message(mainErrorCode.getMessage())
                        .result(errorDetails)
                        .build()
                );
    }

    private String mapAttribute(String message, Map<String, Object> attributes) {
        if (message == null) return "";

        final String MIN_ATTRIBUTE = "min";
        final String MAX_ATTRIBUTE = "max";

        if (attributes.containsKey(MIN_ATTRIBUTE)) {
            String minValue = String.valueOf(attributes.get(MIN_ATTRIBUTE));
            message = message.replace("{" + MIN_ATTRIBUTE + "}", minValue);
        }

        if (attributes.containsKey(MAX_ATTRIBUTE)) {
            String maxValue = String.valueOf(attributes.get(MAX_ATTRIBUTE));
            message = message.replace("{" + MAX_ATTRIBUTE + "}", maxValue);
        }

        return message;
    }
}
