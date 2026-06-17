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

    // GLOBAL & SYSTEM ERRORS (1xxx)
    UNCATEGORIZED_EXCEPTION(1001, "Uncategorized system error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1002, "Invalid error key configuration", HttpStatus.BAD_REQUEST),

    // AUTHENTICATION & AUTHORIZATION ERRORS (4xxx) 
    UNAUTHENTICATED(4001, "Unauthenticated, please login first", HttpStatus.UNAUTHORIZED),

    // USER ERRORS (2xxx)
    USER_ALREADY_EXISTS(2001, "User already exists", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(2002, "User not found or has been deleted", HttpStatus.NOT_FOUND),
    USER_NOT_DELETED(2003, "User has not been deleted yet", HttpStatus.BAD_REQUEST),
    USER_CANNOT_BE_ACTIVATED(2004, "User status is invalid for activation", HttpStatus.BAD_REQUEST),
    USER_ALREADY_DELETED(2005, "User has already been soft-deleted", HttpStatus.BAD_REQUEST),
    USER_CANNOT_BE_DELETED(2006, "Active user cannot be deleted directly", HttpStatus.BAD_REQUEST),
    USER_ALREADY_BLOCKED(2007, "User is already blocked", HttpStatus.BAD_REQUEST),

    // ROLE & PERMISSION ERRORS (3xxx)
    PERMISSION_ALREADY_EXISTS(3001, "Permission already exists", HttpStatus.BAD_REQUEST),
    PERMISSION_NOT_FOUND(3002, "Permission does not exist", HttpStatus.NOT_FOUND),
    ROLE_ALREADY_EXISTS(3003, "Role already exists", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(3004, "Role does not exist", HttpStatus.NOT_FOUND),
    ;
    int code;
    String message;
    HttpStatus statusCode;
}
