package com.example.inventorymobile.transaksi.Model;

import com.example.inventorymobile.product.Model.ProductDTO;

public class DetailTransaksiDTO {
    private int id;
    private int id_barang;
    private int id_transaksi;
    private int quantity;
    private String sub_total;
    private ProductDTO barang;

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId_barang() {
        return id_barang;
    }

    public void setId_barang(int id_barang) {
        this.id_barang = id_barang;
    }

    public int getId_transaksi() {
        return id_transaksi;
    }

    public void setId_transaksi(int id_transaksi) {
        this.id_transaksi = id_transaksi;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getSub_total() {
        return sub_total;
    }

    public void setSub_total(String sub_total) {
        this.sub_total = sub_total;
    }

    public ProductDTO getBarang() {
        return barang;
    }

    public void setBarang(ProductDTO barang) {
        this.barang = barang;
    }
}