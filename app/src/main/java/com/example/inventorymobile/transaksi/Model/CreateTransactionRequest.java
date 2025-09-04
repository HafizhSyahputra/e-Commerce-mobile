package com.example.inventorymobile.transaksi.Model;

import java.util.List;

 public class CreateTransactionRequest {
     private int id_user;
    private String total_harga;
    private String tanggal_pembelian;
    private List<DetailTransaksiDTO> details;

     public CreateTransactionRequest() {
    }


    public int getId_user() {
        return id_user;
    }

    public void setId_user(int id_user) {
        this.id_user = id_user;
    }

    public String getTotal_harga() {
        return total_harga;
    }

    public void setTotal_harga(String total_harga) {
        this.total_harga = total_harga;
    }

    public String getTanggal_pembelian() {
        return tanggal_pembelian;
    }

    public void setTanggal_pembelian(String tanggal_pembelian) {
        this.tanggal_pembelian = tanggal_pembelian;
    }

    public List<DetailTransaksiDTO> getDetails() {
        return details;
    }

    public void setDetails(List<DetailTransaksiDTO> details) {
        this.details = details;
    }
}

