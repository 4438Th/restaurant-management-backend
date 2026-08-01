package com.hth4438.restaurant_management_backend.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
    //    GLOBAL & SYSTEM ERRORS (1000 - 1999)
    UNCATEGORIZED(1001, "Uncategorized system error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1002, "Invalid error key configuration", HttpStatus.BAD_REQUEST),
    INVALID_ARGUMENT(1003, "Invalid request payload format or validation failed", HttpStatus.BAD_REQUEST),
    DATABASE_CONNECTION_ERROR(1005, "Database service is temporarily unavailable. Please try again later.", HttpStatus.SERVICE_UNAVAILABLE),
    METHOD_NOT_ALLOWED(1006, "Method is not allowed", HttpStatus.BAD_REQUEST),
    //    USER MANAGEMENT ERRORS (2000 - 2999)
    USER_ALREADY_EXISTS(2001, "Username already registered in the system", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(2002, "User not found or has been permanently deleted", HttpStatus.NOT_FOUND),
    PHONE_ALREADY_EXISTS(2003, "Phone number already registered in the system", HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_EXISTS(2004, "Email already registered in the system", HttpStatus.BAD_REQUEST),
    USER_ALREADY_DELETED(2005, "User has already been soft-deleted", HttpStatus.BAD_REQUEST),
    USER_NOT_DELETED(2006, "User is currently active and has not been deleted", HttpStatus.BAD_REQUEST),
    USER_SYSTEM_PROTECTED(2007, "It is not possible to delete the system's account", HttpStatus.BAD_REQUEST),

    //    ROLE & PERMISSION ERRORS (3000 - 3999)
    PERMISSION_ALREADY_EXISTS(3001, "Permission name already exists", HttpStatus.BAD_REQUEST),
    PERMISSION_NOT_FOUND(3002, "Requested permission does not exist", HttpStatus.NOT_FOUND),
    ROLE_ALREADY_EXISTS(3003, "Role name already exists", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(3004, "Requested role does not exist", HttpStatus.NOT_FOUND),

    //    AUTHENTICATION & SECURITY ERRORS (4000 - 4999)
    //    AUTHENTICATION (40xx)
    UNAUTHENTICATED(4001, "Authentication is required to access this resource", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(4002, "You do not have permission to access this resource", HttpStatus.FORBIDDEN),
    BAD_CREDENTIALS(4003, "Username or password incorrect", HttpStatus.BAD_REQUEST), // Đã sửa từ 4001 -> 4003 để tránh trùng với UNAUTHENTICATED

    //    TOKEN LIFE CYCLE (41xx)
    TOKEN_INVALID(4101, "Token is invalid, malformed or has been blacklisted", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(4102, "Access token has expired, please refresh token", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_EXPIRED(4103, "Refresh session has expired, please log in again", HttpStatus.UNAUTHORIZED),

    //    VALIDATION ERRORS (5000 - 5999)
    FIELD_REQUIRED(5001, "This field is required", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID_SIZE(5002, "Username must be between {min} and {max} characters long", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID_PATTERN(5003, "Username can only contain letters, numbers, and characters: . _ -", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID_SIZE(5004, "Password must be at least {min} characters long", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID_FORMAT(5005, "Invalid email format", HttpStatus.BAD_REQUEST),
    PHONE_INVALID_FORMAT(5006, "Phone number must be exactly 10 digits", HttpStatus.BAD_REQUEST),
    DOB_INVALID_PAST(5007, "Date of birth must be a date in the past", HttpStatus.BAD_REQUEST),
    ROLES_CANNOT_BE_EMPTY(5008, "The account must be assigned at least one valid role", HttpStatus.BAD_REQUEST),
    DESCRIPTION_INVALID_SIZE(5009, "Description cannot exceed {max} characters", HttpStatus.BAD_REQUEST),
    DISH_NAME_INVALID_SIZE(5010, "Dish name must be between {min} and {max} characters long", HttpStatus.BAD_REQUEST),
    UNIT_INVALID_SIZE(5011, "Unit must be between {min} and {max} characters long", HttpStatus.BAD_REQUEST),
    DISH_PRICE_NEGATIVE(5012, "Price cannot be negative", HttpStatus.BAD_REQUEST),
    DISH_PRICE_TOO_HIGH(5013, "Price exceeds the maximum allowed limit (999,999,999)", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_NAME_INVALID_SIZE(5014, "Menu category name must be between {min} and {max} characters long", HttpStatus.BAD_REQUEST),
    TABLE_NAME_INVALID_SIZE(5015, "Table name must be between {min} and {max} characters long", HttpStatus.BAD_REQUEST),
    TABLE_CAPACITY_NEGATIVE(5016, "Table capacity must be at least {value}", HttpStatus.BAD_REQUEST),
    TABLE_CAPACITY_TOO_HIGH(5017, "Table capacity cannot exceed {value} people", HttpStatus.BAD_REQUEST),
    RESERVATION_TIME_INVALID(5018, "Reservation time invalid", HttpStatus.BAD_REQUEST),
    GUEST_COUNT_INVALID(5019, "Reservations must be at least {min} or more guests.", HttpStatus.BAD_REQUEST),
    NOTE_INVALID_SIZE(5020, "Note cannot exceed {max} characters", HttpStatus.BAD_REQUEST),
    CANCEL_REASON_INVALID_SIZE(5021, "Cancel reason cannot exceed {max} characters", HttpStatus.BAD_REQUEST),
    //    MENU (6000 - 6999)
    //    DISH (60xx)
    DISH_ALREADY_EXISTS(6001, "Dish already registered in the system", HttpStatus.BAD_REQUEST),
    DISH_NOT_FOUND(6002, "Dish not found or has been permanently deleted", HttpStatus.NOT_FOUND),
    DISH_ALREADY_DELETED(6003, "Dish has already been soft-deleted", HttpStatus.BAD_REQUEST),
    DISH_NOT_DELETED(6004, "Dish has not been deleted", HttpStatus.BAD_REQUEST),
    //    MENU_CATEGORY (61xx)
    MENU_CATEGORY_ALREADY_EXISTS(6101, "Menu category already registered in the system", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_NOT_FOUND(6102, "Menu category not found or has been permanently deleted", HttpStatus.NOT_FOUND),
    MENU_CATEGORY_ALREADY_DELETED(6103, "Menu category has already been soft-deleted", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_NOT_DELETED(6104, "Menu category has not been deleted", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_HAS_DISHES(6105, "Menu category has dishes", HttpStatus.BAD_REQUEST),
    //    Table (7000 - 7999)
    TABLE_ALREADY_EXISTS(7001, "Table already registered in the system", HttpStatus.BAD_REQUEST),
    TABLE_NOT_FOUND(7002, "Table not found or has been permanently deleted", HttpStatus.NOT_FOUND),
    TABLE_ALREADY_DELETED(7003, "Table has already been soft-deleted", HttpStatus.BAD_REQUEST),
    TABLE_NOT_DELETED(7004, "Table has not been deleted", HttpStatus.BAD_REQUEST),
    //    Table reservation (8000 - 8999)
    RESERVATION_ALREADY_EXISTS(8001, "Table reservation already registered in the system", HttpStatus.BAD_REQUEST),
    RESERVATION_NOT_FOUND(8002, "Table reservation not found or has been permanently deleted", HttpStatus.NOT_FOUND),
    RESERVATION_TIME_DUPLICATED(8003, "This table has already been reserved for the requested time period", HttpStatus.BAD_REQUEST),
    CAPACITY_INSUFFICIENT(8004, "The table capacity is insufficient", HttpStatus.BAD_REQUEST),
    TABLE_UNAVAILABLE_FOR_BOOKING(8005, "This table is unavailable for booking", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_CANCELLATION(8006, "Table reservation invalid for cancellation", HttpStatus.BAD_REQUEST),
    RESERVATION_CANNOT_UPDATE_FINALIZED(8007, "Unable to update completed table reservation", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_ARRIVAL(8008, "Reservation status invalid for arrival", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_COMPLETION(809, "Reservation status invalid for completion", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_NO_SHOW(8010, "Reservation status invalid for no show", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_DELAY(8011, "Reservation status invalid for delay", HttpStatus.BAD_REQUEST);
    int code;
    String message;
    HttpStatus statusCode;
}