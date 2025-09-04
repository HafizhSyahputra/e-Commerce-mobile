package com.example.inventorymobile.product.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.inventorymobile.R;
import com.example.inventorymobile.product.Model.ProductDTO;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private List<ProductDTO> products;
    private final ProductClickListener listener;
    private Context context;

    // Interface untuk handle click events
    public interface ProductClickListener {
        void onProductClick(ProductDTO product);
        void onAddToCartClick(ProductDTO product);
    }

    public ProductAdapter(List<ProductDTO> products, ProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductDTO product = products.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return products != null ? products.size() : 0;
    }

    public void updateProducts(List<ProductDTO> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView productImage;
        private final TextView productName;
        private final TextView productStock;
        private final TextView productPrice;
        private final MaterialCardView addToCartButton;
        private final MaterialButton confirmAddToCart;
        private final View quantityControlContainer;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productStock = itemView.findViewById(R.id.productStock);
            productPrice = itemView.findViewById(R.id.productPrice);
            addToCartButton = itemView.findViewById(R.id.addToCartButton);
            confirmAddToCart = itemView.findViewById(R.id.confirmAddToCart);
            quantityControlContainer = itemView.findViewById(R.id.quantityControlContainer);
        }

        void bind(final ProductDTO product) {
            // Set nama produk
            productName.setText(product.getNama_barang());

            // Set stok
            String stockText = "Stok: " + product.getStock();
            productStock.setText(stockText);

            // Format dan set harga
            try {
                NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                String priceText = formatter.format(Double.parseDouble(product.getHarga_jual()));
                productPrice.setText(priceText);
            } catch (NumberFormatException e) {
                productPrice.setText(product.getHarga_jual());
            }

            // Load gambar produk
            String imageUrl = product.getImage();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                Glide.with(context)
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_low_stock)
                        .error(R.drawable.ic_low_stock)
                        .centerCrop()
                        .into(productImage);
            } else {
                productImage.setImageResource(R.drawable.ic_low_stock);
            }

            // Setup click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            });

            addToCartButton.setOnClickListener(v -> {
                if (listener != null && product.getStock() > 0) {
                    listener.onAddToCartClick(product);
                    showAddToCartAnimation();
                }
            });

            // Manage visibility dan state berdasarkan stok
            boolean hasStock = product.getStock() > 0;
            addToCartButton.setEnabled(hasStock);
            addToCartButton.setAlpha(hasStock ? 1f : 0.5f);

            if (confirmAddToCart != null) {
                confirmAddToCart.setEnabled(hasStock);
                confirmAddToCart.setOnClickListener(v -> {
                    if (listener != null && hasStock) {
                        listener.onAddToCartClick(product);
                        hideQuantityControls();
                    }
                });
            }
        }

        private void showAddToCartAnimation() {
            // Implementasi animasi saat menambah ke cart
            addToCartButton.animate()
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(100)
                    .withEndAction(() ->
                            addToCartButton.animate()
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(100)
                                    .start())
                    .start();
        }

        private void showQuantityControls() {
            if (quantityControlContainer != null) {
                quantityControlContainer.setVisibility(View.VISIBLE);
            }
        }

        private void hideQuantityControls() {
            if (quantityControlContainer != null) {
                quantityControlContainer.setVisibility(View.GONE);
            }
        }
    }

     private void handleStockUpdate(ProductDTO product, int newStock) {
        product.setStock(newStock);
        notifyDataSetChanged();
    }

    public void filterProducts(String query) {
        // Implementasi filter produk jika diperlukan
    }

    public void sortProducts(String sortBy) {
        // Implementasi sorting produk jika diperlukan
    }

    // Method untuk update single item
    public void updateProduct(ProductDTO updatedProduct) {
        int position = -1;
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == updatedProduct.getId()) {
                position = i;
                break;
            }
        }
        if (position != -1) {
            products.set(position, updatedProduct);
            notifyItemChanged(position);
        }
    }

    // Method untuk menghapus item
    public void removeProduct(int productId) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == productId) {
                products.remove(i);
                notifyItemRemoved(i);
                break;
            }
        }
    }
}