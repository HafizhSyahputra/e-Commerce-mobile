package com.example.inventorymobile.cart.Adapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.inventorymobile.R;
import com.example.inventorymobile.cart.Model.CartDTO;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<CartDTO> cartItems;
    private CartItemListener listener;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public interface CartItemListener {
        void onQuantityChanged(CartDTO item, int newQuantity);
        void onDeleteItem(CartDTO item);
    }

    public CartAdapter(List<CartDTO> cartItems, CartItemListener listener) {
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartDTO item = cartItems.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private ImageView productImage;
        private TextView productName, productPrice, quantityText;
        private ImageButton decreaseButton, increaseButton, deleteButton;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productPrice = itemView.findViewById(R.id.productPrice);
            quantityText = itemView.findViewById(R.id.quantityText);
            decreaseButton = itemView.findViewById(R.id.decreaseButton);
            increaseButton = itemView.findViewById(R.id.increaseButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        void bind(CartDTO item) {
             productName.setText(item.getBarang().getNama_barang());

             try {
                double price = Double.parseDouble(item.getBarang().getHarga_jual());
                productPrice.setText(currencyFormat.format(price));
            } catch (NumberFormatException e) {
                productPrice.setText(item.getBarang().getHarga_jual());
            }

             quantityText.setText(String.valueOf(item.getQuantity()));

             if (item.getBarang().getImage() != null && !item.getBarang().getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(item.getBarang().getImage())
                        .placeholder(R.drawable.dummy_img)
                        .error(R.drawable.dummy_img)
                        .into(productImage);
            } else {
                productImage.setImageResource(R.drawable.dummy_img);
            }

            // Setup click listeners
            decreaseButton.setOnClickListener(v -> {
                int currentQty = item.getQuantity();
                if (currentQty > 1) {
                    listener.onQuantityChanged(item, currentQty - 1);
                }
            });

            increaseButton.setOnClickListener(v -> {
                int currentQty = item.getQuantity();
                if (currentQty < item.getBarang().getStock()) {
                    listener.onQuantityChanged(item, currentQty + 1);
                }
            });

            deleteButton.setOnClickListener(v -> listener.onDeleteItem(item));

             increaseButton.setEnabled(item.getQuantity() < item.getBarang().getStock());
             decreaseButton.setEnabled(item.getQuantity() > 1);
        }
    }

    public void updateItems(List<CartDTO> newItems) {
        this.cartItems = newItems;
        notifyDataSetChanged();
    }
}