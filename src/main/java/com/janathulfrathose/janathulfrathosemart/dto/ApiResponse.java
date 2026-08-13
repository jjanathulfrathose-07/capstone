package com.janathulfrathose.janathulfrathosemart.dto;

/**
 * Standard JSON envelope for every /api/v1 response:
 * success + data, or success=false + error.
 */
public class ApiResponse<T> {

    private boolean success;
    private T data;
    private ApiError error;

    public ApiResponse() {
    }

    private ApiResponse(boolean success, T data, ApiError error) {
        this.success = success;
        this.data = data;
        this.error = error;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static ApiResponse<Void> error(String code, String message) {
        return new ApiResponse<>(false, null, new ApiError(code, message));
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public ApiError getError() {
        return error;
    }
}