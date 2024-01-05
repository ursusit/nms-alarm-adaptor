package org.bes.cmp.server.exception.api;


import org.bes.cmp.server.enums.ApiErrorEnum;

public class ApiException extends RuntimeException {

    private String code;

    public ApiException(ApiErrorEnum apiErrorEnum, Object... objects) {
        super(apiErrorEnum.getMessage(objects));
        this.code = apiErrorEnum.getCode();
    }

    public ApiException(ApiErrorEnum apiErrorEnum) {
        super(apiErrorEnum.getMessage());
        this.code = apiErrorEnum.getCode();
    }

    public ApiException(ApiErrorEnum apiErrorEnum, Throwable cause) {
        super(apiErrorEnum.getMessage(), cause);
        this.code = apiErrorEnum.getCode();
    }

    public ApiException(String code, String message) {
        super(message);
        this.code = code;
    }

    public ApiException(String message) {
        super(message);
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
    }

    public ApiException(Throwable cause) {
        super(cause);
    }
}
