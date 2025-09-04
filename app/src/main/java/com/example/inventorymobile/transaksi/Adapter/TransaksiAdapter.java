package com.example.inventorymobile.transaksi.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.inventorymobile.R;
import com.example.inventorymobile.transaksi.Model.TransaksiDTO;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {
    private List<TransaksiDTO> items;
    private NumberFormat currencyFormat;

    public TransaksiAdapter(List<TransaksiDTO> items) {
        this.items = items;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaksi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransaksiDTO item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private ImageView productImage;
        private TextView productName;
        private TextView productPrice;
        private TextView quantity;
        private TextView totalPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.iv_product);
            productName = itemView.findViewById(R.id.tv_product_name);
            productPrice = itemView.findViewById(R.id.tv_product_price);
            quantity = itemView.findViewById(R.id.tv_quantity);
            totalPrice = itemView.findViewById(R.id.tv_total_price);
        }

        void bind(TransaksiDTO item) {
            productName.setText(item.getName());
            productPrice.setText(currencyFormat.format(item.getPrice()));
            quantity.setText(String.format("x%d", item.getQuantity()));
            totalPrice.setText(currencyFormat.format(item.getPrice() * item.getQuantity()));

            // Load image using Glide
            if (item.getImage() != null && !item.getImage().isEmpty()) {
                Glide.with(productImage.getContext())
                        .load(item.getImage())
                        .placeholder(R.drawable.dummy_img)
                        .into(productImage);
            }
        }
    }
}