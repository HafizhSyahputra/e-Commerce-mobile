package com.example.inventorymobile.transaksi.Model;

public class TransaksiDTO {
    private int id;
    private String name;
    private double price;
    private int quantity;
    private String image;

    private String sub_total;


    public TransaksiDTO(int id, String name, double price, int quantity, String image) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.image = image;
        this.sub_total = String.format("%.0f", quantity * price);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getSub_total() {
        return this.sub_total;
    }

     public double getSubTotal() {
        return quantity * price;
    }
}