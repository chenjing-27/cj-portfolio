package com.timeproject.model;

import java.io.Serializable;

public class Response<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private boolean success;
    private String message;
    private T data;
    private int status;

    public Response() {
    }

    public Response(boolean success, String message, T data, int status) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.status = status;
    }

    public static <T> Response<T> success(T data) {
        return new Response<>(true, "操作成功", data, 200);
    }

    public static <T> Response<T> success(String message, T data) {
        return new Response<>(true, message, data, 200);
    }

    public static <T> Response<T> error(String message, int status) {
        return new Response<>(false, message, null, status);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}