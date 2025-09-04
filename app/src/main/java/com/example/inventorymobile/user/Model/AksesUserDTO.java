package com.example.inventorymobile.user.Model;

public class AksesUserDTO {
    private int id_akses;
    private String role;
    private String code;

    // Getters and Setters
    public int getId_akses() {
        return id_akses;
    }

    public void setId_akses(int id_akses) {
        this.id_akses = id_akses;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
