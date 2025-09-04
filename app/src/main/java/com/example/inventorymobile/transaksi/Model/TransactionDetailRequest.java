package com.example.inventorymobile.transaksi.Model;

public class TransactionDetailRequest {
    private int id_barang;
    private int quantity;
    private String sub_total;

    public TransactionDetailRequest(int id_barang, int quantity, String sub_total) {
        this.id_barang = id_barang;
        this.quantity = quantity;
        this.sub_total = sub_total;
    }

    public int getId_barang() {
        return id_barang;
    }

    public void setId_barang(int id_barang) {
        this.id_barang = id_barang;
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
}
