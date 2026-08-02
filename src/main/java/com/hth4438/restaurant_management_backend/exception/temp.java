package com.hth4438.restaurant_management_backend.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum temp {
    //    GLOBAL & SYSTEM ERRORS (1000 - 1999)
    SYSTEM_UNCATEGORIZED_ERROR(1001, "An uncategorized system error occurred.", HttpStatus.INTERNAL_SERVER_ERROR),
    SYSTEM_KEY_INVALID(1002, "Invalid error key configuration.", HttpStatus.BAD_REQUEST),
    SYSTEM_PAYLOAD_INVALID(1003, "Invalid request payload format or validation failed.", HttpStatus.BAD_REQUEST),
    SYSTEM_DATABASE_UNAVAILABLE(1005, "Database service is temporarily unavailable. Please try again later.", HttpStatus.SERVICE_UNAVAILABLE),
    SYSTEM_METHOD_NOT_ALLOWED(1006, "HTTP request method is not supported for this endpoint.", HttpStatus.METHOD_NOT_ALLOWED),
    //    USER MANAGEMENT ERRORS (2000 - 2999)
    USER_USERNAME_ALREADY_EXISTS(2001, "Username is already registered in the system.", HttpStatus.BAD_REQUEST),
    USER_PROFILE_NOT_FOUND(2002, "User was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    USER_PHONE_ALREADY_EXISTS(2003, "Phone number is already registered in the system.", HttpStatus.BAD_REQUEST),
    USER_EMAIL_ALREADY_EXISTS(2004, "Email address is already registered in the system.", HttpStatus.BAD_REQUEST),
    USER_STATUS_INVALID_FOR_DELETION(2005, "The user status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    USER_STATUS_INVALID_FOR_RESTORATION(2006, "The user status is invalid for restoration.", HttpStatus.BAD_REQUEST),
    USER_DELETE_SYSTEM_PROTECTED(2007, "System-protected accounts cannot be deleted.", HttpStatus.BAD_REQUEST),
    //    ROLE & PERMISSION ERRORS (3000 - 3999)
    PERMISSION_NAME_ALREADY_EXISTS(3001, "Permission name already exists.", HttpStatus.BAD_REQUEST),
    PERMISSION_RECORD_NOT_FOUND(3002, "Requested permission does not exist.", HttpStatus.NOT_FOUND),
    ROLE_NAME_ALREADY_EXISTS(3003, "Role name already exists.", HttpStatus.BAD_REQUEST),
    ROLE_RECORD_NOT_FOUND(3004, "Requested role does not exist.", HttpStatus.NOT_FOUND),
    //    AUTHENTICATION & SECURITY ERRORS (4000 - 4999)
    //    AUTHENTICATION (40xx)
    AUTH_ACCESS_UNAUTHENTICATED(4001, "Authentication is required to access this resource.", HttpStatus.UNAUTHORIZED),
    AUTH_ACCESS_UNAUTHORIZED(4002, "You do not have permission to access this resource.", HttpStatus.FORBIDDEN),
    AUTH_LOGIN_BAD_CREDENTIALS(4003, "Invalid username or password.", HttpStatus.BAD_REQUEST),

    TOKEN_PAYLOAD_INVALID(4101, "Token is invalid, malformed, or has been blacklisted.", HttpStatus.UNAUTHORIZED),
    TOKEN_ACCESS_EXPIRED(4102, "Access token has expired. Please refresh your token.", HttpStatus.UNAUTHORIZED),
    TOKEN_REFRESH_EXPIRED(4103, "Refresh session has expired. Please log in again.", HttpStatus.UNAUTHORIZED),

    //    VALIDATION ERRORS (5000 - 5999)
    VALIDATION_FIELD_REQUIRED(5001, "This field is required.", HttpStatus.BAD_REQUEST),
    USERNAME_SIZE_INVALID(5002, "Username must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    USERNAME_PATTERN_INVALID(5003, "Username can only contain letters, numbers, and symbols: . _ -", HttpStatus.BAD_REQUEST),
    PASSWORD_SIZE_INVALID(5004, "Password must be at least {min} characters long.", HttpStatus.BAD_REQUEST),
    EMAIL_FORMAT_INVALID(5005, "Invalid email address format.", HttpStatus.BAD_REQUEST),
    PHONE_FORMAT_INVALID(5006, "Phone number must consist of exactly 10 digits.", HttpStatus.BAD_REQUEST),
    DOB_PAST_INVALID(5007, "Date of birth must be a valid date in the past.", HttpStatus.BAD_REQUEST),
    ROLES_LIST_EMPTY(5008, "The account must be assigned at least one valid role.", HttpStatus.BAD_REQUEST),
    DESCRIPTION_SIZE_INVALID(5009, "Description cannot exceed {max} characters.", HttpStatus.BAD_REQUEST),
    DISH_NAME_SIZE_INVALID(5010, "Dish name must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    UNIT_SIZE_INVALID(5011, "Unit must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    DISH_PRICE_NEGATIVE(5012, "Price cannot be negative.", HttpStatus.BAD_REQUEST),
    DISH_PRICE_EXCEEDED(5013, "Price exceeds the maximum allowed limit (999,999,999).", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_NAME_SIZE_INVALID(5014, "Menu category name must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    TABLE_NAME_SIZE_INVALID(5015, "Table name must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    TABLE_CAPACITY_TOO_LOW(5016, "Table capacity must be at least {value}.", HttpStatus.BAD_REQUEST),
    TABLE_CAPACITY_EXCEEDED(5017, "Table capacity cannot exceed {value} people.", HttpStatus.BAD_REQUEST),
    RESERVATION_TIME_INVALID(5018, "Reservation time is invalid.", HttpStatus.BAD_REQUEST),
    RESERVATION_GUEST_COUNT_TOO_LOW(5019, "Reservations must be for at least {min} guests.", HttpStatus.BAD_REQUEST),
    NOTE_SIZE_INVALID(5020, "Note cannot exceed {max} characters.", HttpStatus.BAD_REQUEST),
    CANCEL_REASON_SIZE_INVALID(5021, "Cancellation reason cannot exceed {max} characters.", HttpStatus.BAD_REQUEST),
    //    MENU (6000 - 6999)
    //    DISH (60xx)
    DISH_NAME_ALREADY_EXISTS(6001, "Dish is already registered in the system.", HttpStatus.BAD_REQUEST),
    DISH_RECORD_NOT_FOUND(6002, "Dish was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    DISH_STATUS_INVALID_FOR_DELETION(6003, "The dish status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    DISH_STATUS_INVALID_FOR_RESTORATION(6004, "The dish status is invalid for restoration.", HttpStatus.BAD_REQUEST),
    //    MENU_CATEGORY (61xx)
    MENU_CATEGORY_NAME_ALREADY_EXISTS(6101, "Menu category is already registered in the system.", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_RECORD_NOT_FOUND(6102, "Menu category was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    MENU_CATEGORY_STATUS_INVALID_FOR_DELETION(6103, "The dish status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_STATUS_INVALID_FOR_RESTORATION(6104, "The dish status is invalid for restoration.", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_DELETE_HAS_DISHES(6105, "Cannot delete menu category because it contains associated dishes.", HttpStatus.BAD_REQUEST),
    //    Table (7000 - 7999)
    TABLE_NAME_ALREADY_EXISTS(7001, "Table is already registered in the system.", HttpStatus.BAD_REQUEST),
    TABLE_RECORD_NOT_FOUND(7002, "Table was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    TABLE_STATUS_INVALID_FOR_DELETION(7003, "The table status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    TABLE_STATUS_INVALID_FOR_RESTORATION(7004, "The table status is invalid for restoration.", HttpStatus.BAD_REQUEST),
    //    Table reservation (8000 - 8999)
    RESERVATION_RECORD_ALREADY_EXISTS(8001, "Table reservation is already registered in the system.", HttpStatus.BAD_REQUEST),
    RESERVATION_RECORD_NOT_FOUND(8002, "Table reservation was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    RESERVATION_TIME_DUPLICATED(8003, "This table has already been reserved for the requested time period.", HttpStatus.BAD_REQUEST),
    RESERVATION_CAPACITY_INSUFFICIENT(8004, "The selected table capacity is insufficient.", HttpStatus.BAD_REQUEST),
    TABLE_BOOKING_UNAVAILABLE(8005, "This table is currently unavailable for booking.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_CANCELLATION(8006, "Reservation status is invalid for cancellation.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_UPDATE(8007, "Unable to update completed or finalized table reservations.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_ARRIVAL(8008, "Reservation status is invalid for guest arrival.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_COMPLETION(8009, "Reservation status is invalid for completion.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_NO_SHOW(8010, "Reservation status is invalid for marking as no-show.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_DELAY(8011, "Reservation status is invalid for delay updates.", HttpStatus.BAD_REQUEST);
    int code;
    String message;
    HttpStatus statusCode;
}