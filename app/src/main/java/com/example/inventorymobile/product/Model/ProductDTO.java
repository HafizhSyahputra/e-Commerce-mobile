package com.example.inventorymobile.product.Model;

public class ProductDTO {
    private int id;
    private String image;
    private String nama_barang;
    private int category_id;
    private CategoryDTO category;
    private String harga_beli;
    private String harga_jual;
    private int stock;
    private String created_at;
    private String updated_at;

    public ProductDTO(int id, String image, String nama_barang, int category_id,
                      CategoryDTO category, String harga_beli, String harga_jual,
                      int stock, String created_at, String updated_at) {
        this.id = id;
        this.image = image;
        this.nama_barang = nama_barang;
        this.category_id = category_id;
        this.category = category;
        this.harga_beli = harga_beli;
        this.harga_jual = harga_jual;
        this.stock = stock;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getNama_barang() {
        return nama_barang;
    }

    public void setNama_barang(String nama_barang) {
        this.nama_barang = nama_barang;
    }

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public CategoryDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryDTO category) {
        this.category = category;
    }

    public String getHarga_beli() {
        return harga_beli;
    }

    public void setHarga_beli(String harga_beli) {
        this.harga_beli = harga_beli;
    }

    public String getHarga_jual() {
        return harga_jual;
    }

    public void setHarga_jual(String harga_jual) {
        this.harga_jual = harga_jual;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }
}