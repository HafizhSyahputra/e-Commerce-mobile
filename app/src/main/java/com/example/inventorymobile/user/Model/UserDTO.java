package com.example.inventorymobile.user.Model;

public class UserDTO {
    private int id;
    private Integer akses_user_id;
    private String name;
    private String email;
    private String phone;
    private AksesUserDTO akses;

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getAkses_user_id() {
        return akses_user_id;
    }

    public void setAkses_user_id(Integer akses_user_id) {
        this.akses_user_id = akses_user_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public AksesUserDTO getAkses() {
        return akses;
    }

    public void setAkses(AksesUserDTO akses) {
        this.akses = akses;
    }
}

