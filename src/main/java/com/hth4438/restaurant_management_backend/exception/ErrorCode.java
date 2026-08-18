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

    // =========================================================================
    // 10xxx: SYSTEM & GLOBAL ERRORS
    // =========================================================================
    SYSTEM_UNCATEGORIZED_ERROR(10001, "An uncategorized system error occurred.", HttpStatus.INTERNAL_SERVER_ERROR),
    SYSTEM_KEY_INVALID(10002, "Invalid error key configuration.", HttpStatus.BAD_REQUEST),
    SYSTEM_PAYLOAD_INVALID(10003, "Invalid request payload format or validation failed.", HttpStatus.BAD_REQUEST),
    SYSTEM_DATABASE_UNAVAILABLE(10004, "Database service is temporarily unavailable.", HttpStatus.SERVICE_UNAVAILABLE),
    SYSTEM_METHOD_NOT_ALLOWED(10005, "HTTP request method is not supported for this endpoint.", HttpStatus.METHOD_NOT_ALLOWED),

    // =========================================================================
    // 11xxx: COMMON VALIDATION ERRORS
    // =========================================================================
    FIELD_REQUIRED(11001, "This field is required.", HttpStatus.BAD_REQUEST),
    DESCRIPTION_SIZE_INVALID(11002, "Description cannot exceed {max} characters.", HttpStatus.BAD_REQUEST),
    NOTE_SIZE_INVALID(11003, "Note cannot exceed {max} characters.", HttpStatus.BAD_REQUEST),
    CANCEL_REASON_SIZE_INVALID(11004, "Cancellation reason cannot exceed {max} characters.", HttpStatus.BAD_REQUEST),
    QUANTITY_INVALID(11005, "Quantity must be at least {min}.", HttpStatus.BAD_REQUEST),

    // =========================================================================
    // 20xxx: USER, AUTH & PERMISSION
    // =========================================================================
    USER_USERNAME_ALREADY_EXISTS(20001, "Username is already registered in the system.", HttpStatus.BAD_REQUEST),
    USER_PROFILE_NOT_FOUND(20002, "User was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    USER_PHONE_ALREADY_EXISTS(20003, "Phone number is already registered in the system.", HttpStatus.BAD_REQUEST),
    USER_EMAIL_ALREADY_EXISTS(20004, "Email address is already registered in the system.", HttpStatus.BAD_REQUEST),
    USER_STATUS_INVALID_FOR_DELETION(20005, "The user status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    USER_STATUS_INVALID_FOR_RESTORATION(20006, "The user status is invalid for restoration.", HttpStatus.BAD_REQUEST),
    USER_DELETE_SYSTEM_PROTECTED(20007, "System-protected accounts cannot be deleted.", HttpStatus.BAD_REQUEST),

    PERMISSION_NAME_ALREADY_EXISTS(20101, "Permission name already exists.", HttpStatus.BAD_REQUEST),
    PERMISSION_RECORD_NOT_FOUND(20102, "Requested permission does not exist.", HttpStatus.NOT_FOUND),
    ROLE_NAME_ALREADY_EXISTS(20103, "Role name already exists.", HttpStatus.BAD_REQUEST),
    ROLE_RECORD_NOT_FOUND(20104, "Requested role does not exist.", HttpStatus.NOT_FOUND),

    AUTH_ACCESS_UNAUTHENTICATED(20201, "Authentication is required to access this resource.", HttpStatus.UNAUTHORIZED),
    AUTH_ACCESS_UNAUTHORIZED(20202, "You do not have permission to access this resource.", HttpStatus.FORBIDDEN),
    AUTH_LOGIN_BAD_CREDENTIALS(20203, "Invalid username or password.", HttpStatus.BAD_REQUEST),

    TOKEN_PAYLOAD_INVALID(20301, "Token is invalid, malformed, or has been blacklisted.", HttpStatus.UNAUTHORIZED),
    TOKEN_ACCESS_EXPIRED(20302, "Access token has expired. Please refresh your token.", HttpStatus.UNAUTHORIZED),
    TOKEN_REFRESH_EXPIRED(20303, "Refresh session has expired. Please log in again.", HttpStatus.UNAUTHORIZED),

    // Validation User
    USERNAME_SIZE_INVALID(20401, "Username must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    USERNAME_PATTERN_INVALID(20402, "Username can only contain letters, numbers, and symbols.", HttpStatus.BAD_REQUEST),
    PASSWORD_SIZE_INVALID(20403, "Password must be at least {min} characters long.", HttpStatus.BAD_REQUEST),
    EMAIL_FORMAT_INVALID(20404, "Invalid email address format.", HttpStatus.BAD_REQUEST),
    PHONE_FORMAT_INVALID(20405, "Phone number must consist of exactly 10 digits.", HttpStatus.BAD_REQUEST),
    DOB_PAST_INVALID(20406, "Date of birth must be a valid date in the past.", HttpStatus.BAD_REQUEST),
    ROLES_LIST_EMPTY(20407, "The account must be assigned at least one valid role.", HttpStatus.BAD_REQUEST),

    // =========================================================================
    // 30xxx: MENU & DISH
    // =========================================================================
    DISH_NAME_ALREADY_EXISTS(30101, "Dish is already registered in the system.", HttpStatus.BAD_REQUEST),
    DISH_RECORD_NOT_FOUND(30102, "Dish was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    DISH_STATUS_INVALID_FOR_DELETION(30103, "The dish status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    DISH_STATUS_INVALID_FOR_RESTORATION(30104, "The dish status is invalid for restoration.", HttpStatus.BAD_REQUEST),

    MENU_CATEGORY_NAME_ALREADY_EXISTS(30201, "Menu category is already registered in the system.", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_RECORD_NOT_FOUND(30202, "Menu category was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    MENU_CATEGORY_STATUS_INVALID_FOR_DELETION(30203, "The category status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_STATUS_INVALID_FOR_RESTORATION(30204, "The category status is invalid for restoration.", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_DELETE_HAS_DISHES(30205, "Cannot delete menu category because it contains associated dishes.", HttpStatus.BAD_REQUEST),

    // Validation Menu
    DISH_NAME_SIZE_INVALID(30301, "Dish name must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    UNIT_SIZE_INVALID(30302, "Unit must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    DISH_PRICE_NEGATIVE(30303, "Price cannot be negative.", HttpStatus.BAD_REQUEST),
    DISH_PRICE_EXCEEDED(30304, "Price exceeds the maximum allowed limit.", HttpStatus.BAD_REQUEST),
    MENU_CATEGORY_NAME_SIZE_INVALID(30305, "Menu category name must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),

    // =========================================================================
    // 31xxx: TABLE MANAGEMENT
    // =========================================================================
    TABLE_NAME_ALREADY_EXISTS(31101, "Table is already registered in the system.", HttpStatus.BAD_REQUEST),
    TABLE_RECORD_NOT_FOUND(31102, "Table was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    TABLE_STATUS_INVALID_FOR_DELETION(31103, "The table status is invalid for deletion.", HttpStatus.BAD_REQUEST),
    TABLE_STATUS_INVALID_FOR_RESTORATION(31104, "The table status is invalid for restoration.", HttpStatus.BAD_REQUEST),

    // Validation Table
    TABLE_NAME_SIZE_INVALID(31201, "Table name must be between {min} and {max} characters long.", HttpStatus.BAD_REQUEST),
    TABLE_CAPACITY_TOO_LOW(31202, "Table capacity must be at least {value}.", HttpStatus.BAD_REQUEST),
    TABLE_CAPACITY_EXCEEDED(31203, "Table capacity cannot exceed {value} people.", HttpStatus.BAD_REQUEST),

    // =========================================================================
    // 32xxx: TABLE RESERVATION & DEPOSIT
    // =========================================================================
    RESERVATION_RECORD_NOT_FOUND(32101, "Table reservation was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    RESERVATION_TIME_DUPLICATED(32102, "This table has already been reserved for the requested time period.", HttpStatus.BAD_REQUEST),
    RESERVATION_CAPACITY_INSUFFICIENT(32103, "The selected table capacity is insufficient.", HttpStatus.BAD_REQUEST),
    TABLE_BOOKING_UNAVAILABLE(32104, "This table is currently unavailable for booking.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_CANCELLATION(32105, "Reservation status is invalid for cancellation.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_UPDATE(32106, "Unable to update completed or finalized table reservations.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_ARRIVAL(32107, "Reservation status is invalid for guest arrival.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_COMPLETION(32108, "Reservation status is invalid for completion.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_NO_SHOW(32109, "Reservation status is invalid for marking as no-show.", HttpStatus.BAD_REQUEST),
    RESERVATION_STATUS_INVALID_FOR_CONFIRMATION(32110, "Reservation status is invalid for confirmation.", HttpStatus.BAD_REQUEST),
    RESERVATION_TIME_TOO_EARLY(32111, "Reservation time must be at least in advance of the required lead time.", HttpStatus.BAD_REQUEST),
    RESERVATION_TIME_TOO_LATE(32112, "Reservation time exceeds the maximum allowed advance booking window.", HttpStatus.BAD_REQUEST),
    RESERVATION_CHECK_IN_TOO_EARLY(32113, "Check-in is too early. Please wait closer to your reservation time.", HttpStatus.BAD_REQUEST),
    RESERVATION_CHECK_IN_TOO_LATE(32114, "Reservation time has expired for check-in.", HttpStatus.BAD_REQUEST),
    RESERVATION_CHECK_IN_TABLE_NOT_READY(32115, "The reserved table is currently not ready for check-in.", HttpStatus.BAD_REQUEST),
    RESERVATION_MODIFICATION_CUTOFF_EXCEEDED(32116, "Modification or cancellation time limit for this reservation has been exceeded.", HttpStatus.BAD_REQUEST),

    // Validation Reservation & Deposit
    RESERVATION_GUEST_COUNT_TOO_LOW(32201, "Reservations must be for at least {min} guests.", HttpStatus.BAD_REQUEST),
    RESERVATION_TIME_INVALID(32202, "Reservation time must be a date and time in the future.", HttpStatus.BAD_REQUEST),
    DEPOSIT_AMOUNT_INVALID(32203, "Deposit amount must be greater than or equal to {value}.", HttpStatus.BAD_REQUEST),
    DEPOSIT_AMOUNT_INSUFFICIENT(32204, "Paid deposit amount is lower than the required minimum deposit.", HttpStatus.BAD_REQUEST),
    DEPOSIT_AMOUNT_EXCEEDED(32205, "Paid deposit amount exceeds the maximum allowed limit.", HttpStatus.BAD_REQUEST),
    TRANSACTION_REF_TOO_LONG(32206, "Transaction reference code cannot exceed {max} characters.", HttpStatus.BAD_REQUEST),

    // =========================================================================
    // 40xxx: ORDER & ORDER ITEM
    // =========================================================================
    ORDER_RECORD_NOT_FOUND(40101, "Order was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    ORDER_CANNOT_BE_UPDATED(40102, "Cannot update an order that has already been completed or cancelled.", HttpStatus.BAD_REQUEST),
    ORDER_STATUS_INVALID_FOR_CHECKOUT(40103, "Order status is invalid for checkout.", HttpStatus.BAD_REQUEST),
    ORDER_STATUS_INVALID_FOR_CANCELLATION(40104, "Order status is invalid for cancellation.", HttpStatus.BAD_REQUEST),
    ORDER_ACTIVE_EXISTS_FOR_TABLE(40105, "An active order already exists for this table.", HttpStatus.BAD_REQUEST),
    ORDER_CHECKOUT_HAS_UNSERVED_ITEMS(40106, "Cannot checkout order because some items are not served yet.", HttpStatus.BAD_REQUEST),

    ORDER_ITEM_RECORD_NOT_FOUND(40201, "Order item was not found or has been removed.", HttpStatus.NOT_FOUND),
    ORDER_ITEM_CANNOT_BE_DELETED(40202, "Cannot delete an order item that is already being prepared or served.", HttpStatus.BAD_REQUEST),
    ORDER_ITEM_STATUS_INVALID_FOR_UPDATE(40203, "Order item status is invalid for this update action.", HttpStatus.BAD_REQUEST),

    // Validation Order
    ORDER_ITEM_QUANTITY_TOO_LOW(40301, "Order item quantity must be at least {value}.", HttpStatus.BAD_REQUEST),
    ORDER_ITEMS_LIST_EMPTY(40302, "At least one order item must be selected.", HttpStatus.BAD_REQUEST),
    ORDER_ITEM_ID_REQUIRED(40303, "Order item ID must not be blank.", HttpStatus.BAD_REQUEST),

    // =========================================================================
    // 50xxx: PAYMENT & INVOICE
    // =========================================================================
    INVOICE_NOT_FOUND(50101, "Invoice was not found or has been permanently deleted.", HttpStatus.NOT_FOUND),
    ACTIVE_INVOICE_ALREADY_EXISTS(50102, "An active invoice already exists for this target.", HttpStatus.BAD_REQUEST),
    INVOICE_NOT_PAYABLE(50103, "Invoice is already paid or cancelled and cannot accept new payments.", HttpStatus.BAD_REQUEST),
    PAID_INVOICE_CANNOT_BE_CANCELLED(50104, "Cannot cancel an invoice that has already been fully paid.", HttpStatus.BAD_REQUEST),
    TRANSACTION_NOT_FOUND(50201, "Payment transaction was not found.", HttpStatus.NOT_FOUND),
    TRANSACTION_FAILED(50202, "Payment transaction execution failed.", HttpStatus.BAD_REQUEST),
    UNSUPPORTED_PAYMENT_METHOD(50203, "Unsupported payment method.", HttpStatus.BAD_REQUEST),
    // Validation Payment & Invoice
    AMOUNT_INVALID(50301, "Amount must be a non-negative value.", HttpStatus.BAD_REQUEST),
    NOTE_SIZE_EXCEEDED(50302, "Note content exceeds the maximum allowed length.", HttpStatus.BAD_REQUEST);

    int code;
    String message;
    HttpStatus statusCode;
}