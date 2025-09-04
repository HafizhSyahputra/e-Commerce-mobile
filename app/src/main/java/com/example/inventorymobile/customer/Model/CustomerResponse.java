package com.example.inventorymobile.customer.Model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CustomerResponse {
    @SerializedName("status")
    private Status status;

    @SerializedName("result")
    private Result result;

    public static class Status {
        @SerializedName("code")
        private int code;

        @SerializedName("description")
        private String description;

        public int getCode() { return code; }
        public String getDescription() { return description; }
    }

    public static class Result {
        @SerializedName("id")
        private int id;

        @SerializedName("email")
        private String email;

        @SerializedName("alamat")
        private String alamat;

        @SerializedName("customer_name")
        private String customer_name;

        @SerializedName("phone")
        private String phone;

        @SerializedName("created_at")
        private String created_at;

        @SerializedName("updated_at")
        private String updated_at;

        @SerializedName("Penjualan")
        private List<Object> penjualan;

        // Getters
        public int getId() { return id; }
        public String getEmail() { return email; }
        public String getAlamat() { return alamat; }
        public String getCustomerName() { return customer_name; }
        public String getPhone() { return phone; }
    }

    public Status getStatus() { return status; }
    public Result getResult() { return result; }
}