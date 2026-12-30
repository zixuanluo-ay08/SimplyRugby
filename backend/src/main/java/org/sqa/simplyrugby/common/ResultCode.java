package org.sqa.simplyrugby.common;

/**
 * Response Status Codes
 */
public enum ResultCode {
    SUCCESS(200, "Operation successful"),
    FAILED(500, "Operation failed"),
    VALIDATE_FAILED(404, "Parameter validation failed"),
    UNAUTHORIZED(401, "Not logged in or token has expired"),
    FORBIDDEN(403, "No relevant permissions"),
    USERNAME_OR_PASSWORD_ERROR(405, "Username or password incorrect"),
    USER_EXIST(406, "User already exists"),
    DB_ERROR(500, "Database operation failed"),
    
    // Parameter errors 1000-1999
    PARAM_IS_INVALID(1001, "Invalid parameter"),
    PARAM_IS_BLANK(1002, "Parameter is empty"),
    PARAM_TYPE_ERROR(1003, "Parameter type error"),
    PARAM_NOT_COMPLETE(1004, "Missing parameter"),
    
    // User errors 2000-2999
    USER_NOT_LOGGED_IN(2001, "User not logged in"),
    USER_LOGIN_ERROR(2002, "Account does not exist or password is incorrect"),
    USER_ACCOUNT_FORBIDDEN(2003, "Account has been disabled"),
    USER_NOT_EXIST(2004, "User does not exist"),
    USER_HAS_EXISTED(2005, "User already exists"),
    USER_PASSWORD_ERROR(2006, "Password incorrect"),
    
    // Business errors 3000-3999
    BUSINESS_ERROR(3001, "Business logic exception"),
    DATA_NOT_FOUND(3002, "Data not found"),
    DATA_IS_WRONG(3003, "Data is incorrect"),
    DATA_ALREADY_EXISTED(3004, "Data already exists"),
    
    // System errors 4000-4999
    SYSTEM_INNER_ERROR(4001, "Internal system error"),
    SYSTEM_BUSY(4002, "System is busy, please try again later"),
    
    // Interface errors 5000-5999
    INTERFACE_INNER_INVOKE_ERROR(5001, "Internal system interface call exception"),
    INTERFACE_OUTER_INVOKE_ERROR(5002, "External system interface call exception"),
    INTERFACE_FORBIDDEN(5003, "Interface access forbidden"),
    INTERFACE_ADDRESS_INVALID(5004, "Invalid interface address"),
    INTERFACE_REQUEST_TIMEOUT(5005, "Interface request timeout"),
    INTERFACE_EXCEED_LOAD(5006, "Interface load is too high");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
} 