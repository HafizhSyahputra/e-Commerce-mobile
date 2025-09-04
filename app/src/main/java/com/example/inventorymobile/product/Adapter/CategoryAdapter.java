package com.example.inventorymobile.product.Adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventorymobile.R;
import com.example.inventorymobile.product.Model.CategoryDTO;
import com.example.inventorymobile.product.Model.ProductDTO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    private List<CategoryDTO> categories;
    private Map<Integer, Integer> categoryItemCounts;
    private final OnCategoryClickListener listener;
    private static final String TAG = "CategoryAdapter";

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryDTO category);
    }

    public CategoryAdapter(List<CategoryDTO> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
        this.categoryItemCounts = new HashMap<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryDTO category = categories.get(position);

        // Debug log
        Log.d(TAG, "Binding category: " + category.getName());

        // Set nama kategori
        holder.categoryName.setText(category.getName());

        // Set jumlah item
        int itemCount = categoryItemCounts.getOrDefault(category.getId(), 0);
        String itemCountText = itemCount + " " + (itemCount == 1 ? "Item" : "Items");
        holder.itemCount.setText(itemCountText);

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(category);
                Log.d(TAG, "Category clicked: " + category.getName());
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    public void updateCategories(List<CategoryDTO> newCategories) {
        Log.d(TAG, "Updating categories: " + newCategories.size());
        this.categories = newCategories;
        notifyDataSetChanged();
    }

    public void updateCategoryItemCounts(List<ProductDTO> products) {
        Log.d(TAG, "Updating category item counts with " + products.size() + " products");
        categoryItemCounts.clear();

        for (ProductDTO product : products) {
            int categoryId = product.getCategory_id();
            categoryItemCounts.put(categoryId,
                    categoryItemCounts.getOrDefault(categoryId, 0) + 1);
        }

        // Debug log untuk memeriksa hasil perhitungan
        for (Map.Entry<Integer, Integer> entry : categoryItemCounts.entrySet()) {
            Log.d(TAG, "Category ID: " + entry.getKey() + ", Count: " + entry.getValue());
        }

        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView categoryName;
        final TextView itemCount;

        ViewHolder(View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.categoryName);
            itemCount = itemView.findViewById(R.id.itemCount);

            // Memastikan TextView tidak null
            if (categoryName == null) {
                Log.e(TAG, "categoryName TextView is null");
            }
            if (itemCount == null) {
                Log.e(TAG, "itemCount TextView is null");
            }
        }
    }

    // Method tambahan untuk debugging
    public void logCurrentState() {
        Log.d(TAG, "Current Adapter State:");
        Log.d(TAG, "Number of categories: " + (categories != null ? categories.size() : 0));
        Log.d(TAG, "Number of category counts: " + categoryItemCounts.size());

        if (categories != null) {
            for (CategoryDTO category : categories) {
                int count = categoryItemCounts.getOrDefault(category.getId(), 0);
                Log.d(TAG, String.format("Category: %s (ID: %d), Count: %d",
                        category.getName(), category.getId(), count));
            }
        }
    }
}