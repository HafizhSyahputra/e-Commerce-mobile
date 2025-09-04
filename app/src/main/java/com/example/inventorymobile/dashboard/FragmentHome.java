package com.example.inventorymobile.dashboard;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventorymobile.API.ApiConfig;
import com.example.inventorymobile.API.ApiResponse;
import com.example.inventorymobile.R;
import com.example.inventorymobile.cart.CartActivity;
import com.example.inventorymobile.cart.Model.CartDTO;
import com.example.inventorymobile.utils.SessionManager;
import com.example.inventorymobile.product.Adapter.CategoryAdapter;
import com.example.inventorymobile.product.Adapter.ProductAdapter;
import com.example.inventorymobile.product.Model.CategoryDTO;
import com.example.inventorymobile.product.Model.ProductDTO;
import com.example.inventorymobile.product.ProductActivity;
 import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONObject;

import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.List;

public class FragmentHome extends Fragment {
    private RecyclerView categoriesRecyclerView;
    private RecyclerView productsRecyclerView;
    private EditText searchEdit;
    private TextView userNameTextView;
    private MaterialCardView filterButton;
    private MaterialButton viewAllCategories;
    private MaterialButton seeAllProducts;

    private SessionManager sessionManager;
    private ProductAdapter productAdapter;
    private CategoryAdapter categoryAdapter;
    private List<ProductDTO> allProducts = new ArrayList<>();
    private View view;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_home, container, false);
        initializeViews();
        setupRecyclerViews();
        setupListeners();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
         loadData();
    }

    private void initializeViews() {
        sessionManager = new SessionManager(requireContext());

        userNameTextView = view.findViewById(R.id.userNameTextView);
        searchEdit = view.findViewById(R.id.searchEdit);
        filterButton = view.findViewById(R.id.filterButton);
        productsRecyclerView = view.findViewById(R.id.productsRecyclerView);
        categoriesRecyclerView = view.findViewById(R.id.categoriesRecyclerView);
        viewAllCategories = view.findViewById(R.id.viewAllCategories);
        seeAllProducts = view.findViewById(R.id.seeAllProducts);

        cartBadge = view.findViewById(R.id.cartBadge);
        cartContainer = view.findViewById(R.id.cartContainer);
        viewCartFab = view.findViewById(R.id.viewCartFab);

        String userName = sessionManager.getUserName();
        if (userName != null && !userName.isEmpty()) {
            userNameTextView.setText(userName);
        }

        setupCart();
    }

    private TextView cartBadge;
    private View cartContainer;
    private ExtendedFloatingActionButton viewCartFab;

    private void setupCart() {
        // Navigate to CartActivity when cart icon or FAB is clicked
        cartContainer.setOnClickListener(v -> navigateToCart());
        viewCartFab.setOnClickListener(v -> navigateToCart());
    }

    private void navigateToCart() {
        Intent intent = new Intent(requireContext(), CartActivity.class);
        startActivity(intent);
    }

    private void addToCart(ProductDTO product) {
         if (product.getStock() <= 0) {
            Toast.makeText(requireContext(), "Stok produk habis", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                // Setup connection
                HttpURLConnection conn = ApiConfig.setupConnection(
                        ApiConfig.CART_URL,
                        "POST",
                        requireContext()
                );

                // Prepare request body
                JSONObject jsonRequest = new JSONObject();
                jsonRequest.put("id_barang", product.getId());
                jsonRequest.put("quantity", 1); // Default quantity 1
                jsonRequest.put("id_user", sessionManager.getUserId());

                // Send request
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonRequest.toString().getBytes("utf-8"));
                }

                // Handle response
                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK ||
                        conn.getResponseCode() == HttpURLConnection.HTTP_CREATED) {

                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(),
                                "Produk berhasil ditambahkan ke keranjang",
                                Toast.LENGTH_SHORT).show();
                        fetchCartCount(); // Update cart badge
                    });
                } else {
                    ApiResponse errorResponse = ApiConfig.handleErrorResponse(conn);
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(),
                                    errorResponse.getMessage(),
                                    Toast.LENGTH_SHORT).show()
                    );
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    private void updateCartBadge(int count) {
        if (cartBadge != null) {
            requireActivity().runOnUiThread(() -> {
                if (count > 0) {
                    cartBadge.setVisibility(View.VISIBLE);
                    cartBadge.setText(String.valueOf(count));
                } else {
                    cartBadge.setVisibility(View.GONE);
                }
            });
        }
    }
    private void fetchCartCount() {
        new Thread(() -> {
            try {
                HttpURLConnection conn = ApiConfig.setupConnection(
                        ApiConfig.CART_URL,
                        "GET",
                        requireContext()
                );

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    ApiResponse response = ApiConfig.handleSuccessResponse(conn);
                    if (response.isSuccess() && response.getData() != null) {
                        // Parse response to get cart items
                        Type listType = new TypeToken<ArrayList<CartDTO>>(){}.getType();
                        List<CartDTO> cartItems = new Gson().fromJson(
                                response.getData().toString(),
                                listType
                        );

                        // Update badge di UI thread
                        requireActivity().runOnUiThread(() ->
                                updateCartBadge(cartItems.size())
                        );
                    }
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchCartCount();
    }

    private void setupRecyclerViews() {
        GridLayoutManager gridLayoutManager = new GridLayoutManager(requireContext(), 2);
        productsRecyclerView.setLayoutManager(gridLayoutManager);
        productsRecyclerView.setHasFixedSize(true);

        // Modify ProductAdapter initialization to handle add to cart
        productAdapter = new ProductAdapter(new ArrayList<>(), new ProductAdapter.ProductClickListener() {
            @Override
            public void onProductClick(ProductDTO product) {
                Toast.makeText(requireContext(),
                        "Selected: " + product.getNama_barang(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAddToCartClick(ProductDTO product) {
                addToCart(product);
            }
        });

        productsRecyclerView.setAdapter(productAdapter);

         int ProductSpacing = (int) (8 * requireContext().getResources().getDisplayMetrics().density);
        productsRecyclerView.addItemDecoration(new GridSpacingItemDecoration(2, ProductSpacing, true));

        if (categoriesRecyclerView != null) {
            LinearLayoutManager categoryLayoutManager =
                    new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false);
            categoriesRecyclerView.setLayoutManager(categoryLayoutManager);

             categoryAdapter = new CategoryAdapter(new ArrayList<>(), category -> {
                if (category != null) {
                    filterProductsByCategory(category.getId());
                    Toast.makeText(requireContext(),
                            "Selected category: " + category.getName(),
                            Toast.LENGTH_SHORT).show();
                }
            });

            categoriesRecyclerView.setAdapter(categoryAdapter);

             int CategorySpacing = (int) (8 * requireContext().getResources().getDisplayMetrics().density);
            categoriesRecyclerView.addItemDecoration(new LinearSpacingItemDecoration(CategorySpacing, LinearLayoutManager.HORIZONTAL));
        }
    }

    private static class LinearSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private final int spacing;
        private final int orientation;

        public LinearSpacingItemDecoration(int spacing, int orientation) {
            this.spacing = spacing;
            this.orientation = orientation;
        }

        @Override
        public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                   @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            if (orientation == LinearLayoutManager.HORIZONTAL) {
                outRect.left = position == 0 ? spacing : spacing / 2;
                outRect.right = position == parent.getAdapter().getItemCount() - 1 ? spacing : spacing / 2;
            }
        }
    }

    private void setupListeners() {
        if (searchEdit != null) {
            searchEdit.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterProducts(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (filterButton != null) {
            filterButton.setOnClickListener(v -> {
                Toast.makeText(requireContext(), "Filter clicked", Toast.LENGTH_SHORT).show();
            });
        }

        if (viewAllCategories != null) {
            viewAllCategories.setOnClickListener(v -> {
                Toast.makeText(requireContext(), "View all categories clicked", Toast.LENGTH_SHORT).show();
            });
        }

        if (seeAllProducts != null) {
            seeAllProducts.setOnClickListener(v -> {
                Toast.makeText(requireContext(), "See all products clicked", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void loadData() {
        // Load Products
        ProductActivity.getAllProducts(requireContext(), new ProductActivity.ProductCallback() {
            @Override
            public void onSuccess(List<ProductDTO> products) {
                if (isAdded()) {
                    Log.d("FragmentHome", "Products loaded: " + products.size());
                    allProducts = products;
                    if (productAdapter != null) {
                        productAdapter.updateProducts(products);
                    }
                    // Update category item counts
                    if (categoryAdapter != null) {
                        categoryAdapter.updateCategoryItemCounts(products);
                    }
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    Log.e("FragmentHome", "Error loading products: " + message);
                    Toast.makeText(requireContext(),
                            "Error loading products: " + message,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Load Categories
        ProductActivity.getAllCategories(requireContext(), new ProductActivity.CategoryCallback() {
            @Override
            public void onSuccess(List<CategoryDTO> categories) {
                if (isAdded()) {
                    Log.d("FragmentHome", "Categories loaded: " + categories.size());
                    if (categoryAdapter != null) {
                        categoryAdapter.updateCategories(categories);
                        // Update item counts jika products sudah dimuat
                        if (!allProducts.isEmpty()) {
                            categoryAdapter.updateCategoryItemCounts(allProducts);
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    Log.e("FragmentHome", "Error loading categories: " + message);
                    Toast.makeText(requireContext(),
                            "Error loading categories: " + message,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void filterProducts(String query) {
        if (query.isEmpty()) {
            productAdapter.updateProducts(allProducts);
            return;
        }

        List<ProductDTO> filteredList = new ArrayList<>();
        for (ProductDTO product : allProducts) {
            if (product.getNama_barang().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(product);
            }
        }
        productAdapter.updateProducts(filteredList);
    }


    private void filterProductsByCategory(int categoryId) {
        List<ProductDTO> filteredList = new ArrayList<>();
        for (ProductDTO product : allProducts) {
            if (product.getCategory_id() == categoryId) {
                filteredList.add(product);
            }
        }
        productAdapter.updateProducts(filteredList);
    }

    // Grid Spacing Decoration
    public static class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private final int spanCount;
        private final int spacing;
        private final boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                   @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            int column = position % spanCount;

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount;
                outRect.right = (column + 1) * spacing / spanCount;

                if (position < spanCount) {
                    outRect.top = spacing;
                }
                outRect.bottom = spacing;
            } else {
                outRect.left = column * spacing / spanCount;
                outRect.right = spacing - (column + 1) * spacing / spanCount;
                if (position >= spanCount) {
                    outRect.top = spacing;
                }
            }
        }
    }
}