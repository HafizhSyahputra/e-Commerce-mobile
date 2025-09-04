// CartDTO.java  
package com.example.inventorymobile.cart.Model;

import com.example.inventorymobile.product.Model.ProductDTO;
import com.example.inventorymobile.user.Model.UserDTO;
import com.google.gson.annotations.SerializedName;

public class CartDTO {
    private int id;

    @SerializedName("id_user")
    private int userId;

    @SerializedName("id_barang")
    private int productId;

    private int quantity;

    @SerializedName("barang")
    private ProductDTO barang;

    @SerializedName("user")
    private UserDTO user;
    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public CartDTO() {}

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public ProductDTO getBarang() { return barang; }
    public UserDTO getUser() {
        return user;
    }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

    // Setters  
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setProductId(int productId) { this.productId = productId; }

    public void setUser(UserDTO user) {
        this.user = user;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public void setBarang(ProductDTO barang) { this.barang = barang; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartDTO cartDTO = (CartDTO) o;
        return id == cartDTO.id;
    }
}