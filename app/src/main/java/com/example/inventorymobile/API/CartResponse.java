package com.example.inventorymobile.API;

public class CartResponse {
    private boolean success;
    private String message;
    private Object data;
    private Object result;

    public CartResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public CartResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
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

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}