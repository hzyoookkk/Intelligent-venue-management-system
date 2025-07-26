package com.example.entity;

import lombok.Data;

@Data
public class RestBean<T> {
    private int status;
    private Boolean success;
    private T data;
    private String message;

    private RestBean(int status, Boolean success, T data, String message) {
        this.status = status;
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public static <T> RestBean<T> success() {
        return new RestBean<>(200, true, null, null);
    }

    public static <T> RestBean<T> success(T data) {
        return new RestBean<>(200, true, data, null);
    }

    public static <T> RestBean<T> failure(int status) {
        return new RestBean<>(status, false, null, null);
    }

    public static <T> RestBean<T> failure(int status, String message) {
        return new RestBean<>(status, false, null, message);
    }
}
