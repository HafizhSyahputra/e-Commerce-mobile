package com.example.inventorymobile.transaksi.Model;

import java.util.List;

public class TransaksiResponse {
    private boolean success;
    private String message;
    private TransactionData data;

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

    public TransactionData getData() {
        return data;
    }

    public void setData(TransactionData data) {
        this.data = data;
    }

    public static class TransactionData {
        private int id;
        private String code;
        private String status;
        private String total_harga;
        private String tanggal_pembelian;
        private List<DetailTransaksiDTO> detailTransaksi; // Ubah nama variabel

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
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

        public List<DetailTransaksiDTO> getDetailTransaksi() {
            return detailTransaksi;
        }

        public void setDetailTransaksi(List<DetailTransaksiDTO> detailTransaksi) {
            this.detailTransaksi = detailTransaksi;
        }
    }
}