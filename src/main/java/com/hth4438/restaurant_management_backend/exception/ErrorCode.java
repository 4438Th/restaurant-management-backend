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
    //    Global Errors (1xxx)
    UNCATEGORIZED_EXCEPTION(1001, "Permission does not exist", HttpStatus.NOT_FOUND),
    INVALID_KEY(1002, "Invalid error key", HttpStatus.BAD_REQUEST),
    //    Authentication & User (2xxx)
    USER_ALREADY_EXIST(2001, "User already exist", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(2002, "User not found or has been deleted", HttpStatus.NOT_FOUND),
    USER_NOT_DELETED(2003, "User not deleted yet", HttpStatus.BAD_REQUEST),
    USER_ALREADY_DELETED(2005, "User has already been soft-deleted", HttpStatus.BAD_REQUEST),
    USER_CANNOT_BE_ACTIVATED(2004, "User cannot be activated", HttpStatus.BAD_REQUEST),
    USER_CANNOT_BE_DELETED(2006, "User cannot be deleted", HttpStatus.BAD_REQUEST),
    USER_ALREADY_BLOCKED(2007, "User is already blocked", HttpStatus.BAD_REQUEST),
    //    Role & Permission (3xxx)
    PERMISSION_ALREADY_EXIST(3001, "Permission already exist", HttpStatus.BAD_REQUEST),
    PERMISSION_NOT_FOUND(3002, "Permission does not exist", HttpStatus.NOT_FOUND),
    ROLE_ALREADY_EXIST(3003, "Role already exist", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(3004, "Role does not exist", HttpStatus.NOT_FOUND),
    ;
    int code;
    String message;
    HttpStatus statusCode;
}
