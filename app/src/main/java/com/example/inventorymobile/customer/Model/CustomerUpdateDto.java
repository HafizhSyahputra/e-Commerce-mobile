package com.example.inventorymobile.customer.Model;

public class CustomerUpdateDto {
    private String customer_name;
    private String phone;
    private String alamat;

    public CustomerUpdateDto(String customer_name, String phone, String alamat) {
        this.customer_name = customer_name;
        this.phone = phone;
        this.alamat = alamat;
    }

    // Getters
    public String getCustomerName() { return customer_name; }
    public String getPhone() { return phone; }
    public String getAlamat() { return alamat; }

    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}