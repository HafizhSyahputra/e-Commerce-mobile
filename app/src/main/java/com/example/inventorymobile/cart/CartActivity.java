package com.example.inventorymobile.cart;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.inventorymobile.API.ApiConfig;
import com.example.inventorymobile.API.CartResponse;
import com.example.inventorymobile.R;
import com.example.inventorymobile.cart.Adapter.CartAdapter;
import com.example.inventorymobile.cart.Model.CartDTO;
import com.example.inventorymobile.transaksi.Model.TransaksiDTO;
import com.example.inventorymobile.transaksi.TransaksiActivity;
import com.example.inventorymobile.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.json.JSONObject;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartItemListener {
    private RecyclerView cartRecyclerView;
    private CartAdapter cartAdapter;
    private TextView totalPriceText;
    private Button checkoutButton;
    private List<CartDTO> cartItems;
    private final Gson gson = new Gson();
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private SessionManager sessionManager;
    private View loadingView;
    private View emptyStateView;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        sessionManager = new SessionManager(this);
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        fetchCartItems();
    }

    private void initializeViews() {
        cartRecyclerView = findViewById(R.id.recyclerView);
        totalPriceText = findViewById(R.id.totalPriceText);
        checkoutButton = findViewById(R.id.checkoutButton);
        checkoutButton.setOnClickListener(v -> handleCheckout());
        loadingView = findViewById(R.id.loadingView);
        emptyStateView = findViewById(R.id.emptyStateView);

         swipeRefreshLayout = findViewById(R.id.swipeRefresh);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            fetchCartItems();
            swipeRefreshLayout.setRefreshing(false);
        });

         Button btnStartShopping = findViewById(R.id.btnStartShopping);
        btnStartShopping.setOnClickListener(v -> finish());
    }

    private void logDebug(String message) {
        Log.d("CartActivity", message);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchCartItems();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(cartItems, this);
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartRecyclerView.setAdapter(cartAdapter);
    }

    private void fetchCartItems() {
        logDebug("Start fetching cart items");
        showLoading(true);

        String userId = String.valueOf(sessionManager.getUserId());
        logDebug("Fetching for user ID: " + userId);

        String url = ApiConfig.CART_URL + "/user/" + userId;
        logDebug("Request URL: " + url);

        new Thread(() -> {
            try {
                HttpURLConnection conn = ApiConfig.setupConnection(url, "GET", this);

                int responseCode = conn.getResponseCode();
                logDebug("Response code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    CartResponse response = ApiConfig.handleCartSuccessResponse(conn);
                    logDebug("Response success: " + response.isSuccess());
                    logDebug("Response result: " + (response.getResult() != null ? response.getResult().toString() : "null"));

                    if (response.isSuccess() && response.getResult() != null) {
                        Type listType = new TypeToken<ArrayList<CartDTO>>(){}.getType();
                        List<CartDTO> items = gson.fromJson(response.getResult().toString(), listType);
                        logDebug("Parsed items count: " + items.size());

                        runOnUiThread(() -> {
                            cartItems.clear();
                            cartItems.addAll(items);
                            cartAdapter.notifyDataSetChanged();
                            updateTotalPrice();
                            updateEmptyState();
                            showLoading(false);
                            logDebug("UI updated successfully");
                        });
                    } else {
                        logDebug("Response success but no result");
                        runOnUiThread(() -> {
                            showLoading(false);
                            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
                            updateEmptyState();
                        });
                    }
                } else {
                    logDebug("Error response code: " + responseCode);
                    handleError(conn);
                    runOnUiThread(() -> showLoading(false));
                }
                conn.disconnect();
            } catch (Exception e) {
                logDebug("Exception: " + e.getMessage());
                e.printStackTrace();
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Error: " + e.getMessage());
                    updateEmptyState();
                });
            }
        }).start();
    }

    private void showLoading(boolean show) {
        runOnUiThread(() -> {
            if (loadingView != null) {
                loadingView.setVisibility(show ? View.VISIBLE : View.GONE);
            }
            if (cartRecyclerView != null) {
                cartRecyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
            }
        });
    }

    private void updateEmptyState() {
        runOnUiThread(() -> {
            if (cartItems == null || cartItems.isEmpty()) {
                if (emptyStateView != null) emptyStateView.setVisibility(View.VISIBLE);
                if (cartRecyclerView != null) cartRecyclerView.setVisibility(View.GONE);
                if (totalPriceText != null) totalPriceText.setVisibility(View.GONE);
                if (checkoutButton != null) checkoutButton.setVisibility(View.GONE);
            } else {
                if (emptyStateView != null) emptyStateView.setVisibility(View.GONE);
                if (cartRecyclerView != null) cartRecyclerView.setVisibility(View.VISIBLE);
                if (totalPriceText != null) totalPriceText.setVisibility(View.VISIBLE);
                if (checkoutButton != null) checkoutButton.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onQuantityChanged(CartDTO item, int newQuantity) {
        new Thread(() -> {
            try {
                HttpURLConnection conn = ApiConfig.setupConnection(
                        ApiConfig.CART_URL + "/" + item.getId(),
                        "PATCH",
                        this
                );

                JSONObject jsonRequest = new JSONObject();
                jsonRequest.put("quantity", newQuantity);

                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonRequest.toString().getBytes("utf-8"));
                }

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    CartResponse response = ApiConfig.handleCartSuccessResponse(conn);
                    logResponse("Quantity Update", response);
                    if (response.isSuccess() && response.getResult() != null) {
                        CartDTO updatedItem = gson.fromJson(
                                response.getResult().toString(),
                                CartDTO.class
                        );
                        runOnUiThread(() -> {
                            // Update item langsung
                            int position = cartItems.indexOf(item);
                            if (position != -1) {
                                // Update quantity saja jika parse gagal
                                if (updatedItem != null) {
                                    cartItems.set(position, updatedItem);
                                } else {
                                    item.setQuantity(newQuantity);
                                }
                                cartAdapter.notifyItemChanged(position);
                                updateTotalPrice();
                            }
                        });
                    } else {
                        runOnUiThread(() -> {
                             cartAdapter.notifyDataSetChanged();
                            showError("Gagal mengubah quantity");
                        });
                    }
                } else {
                    handleError(conn);
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                     cartAdapter.notifyDataSetChanged();
                    showError("Error: " + e.getMessage());
                });
            }
        }).start();
    }

    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
            return;
        }

         List<TransaksiDTO> transactionItems = new ArrayList<>();
        double subtotal = 0;

        for (CartDTO item : cartItems) {
            double price = Double.parseDouble(item.getBarang().getHarga_jual().replaceAll("[^\\d.]", ""));
            TransaksiDTO transactionItem = new TransaksiDTO(
                    item.getBarang().getId(),
                    item.getBarang().getNama_barang(),
                    price,
                    item.getQuantity(),
                    item.getBarang().getImage()
            );
            transactionItems.add(transactionItem);
            subtotal += price * item.getQuantity();
        }

        // Save to SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("TransactionData", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        Gson gson = new Gson();
        String itemsJson = gson.toJson(transactionItems);

        editor.putString("transaction_items", itemsJson);
        editor.putFloat("subtotal", (float) subtotal);
        editor.putFloat("shipping", 20000f);
        editor.apply();

         Intent intent = new Intent(this, TransaksiActivity.class);
        startActivity(intent);
    }

    @Override
    public void onDeleteItem(CartDTO item) {
        new Thread(() -> {
            try {
                HttpURLConnection conn = ApiConfig.setupConnection(
                        ApiConfig.CART_URL + "/" + item.getId(),
                        "DELETE",
                        this
                );

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() -> {
                        cartItems.remove(item);
                        cartAdapter.notifyDataSetChanged();
                        updateTotalPrice();
                        updateEmptyState();
                        Toast.makeText(this, "Item berhasil dihapus", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    handleError(conn);
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                showError("Error: " + e.getMessage());
            }
        }).start();
    }

    private void updateTotalPrice() {
        double total = 0;
        for (CartDTO item : cartItems) {
            try {
                double price = Double.parseDouble(item.getBarang().getHarga_jual().replaceAll("[^\\d.]", ""));
                total += price * item.getQuantity();
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        totalPriceText.setText(String.format("Total: %s", currencyFormat.format(total)));
    }

    private void handleError(HttpURLConnection conn) throws Exception {
        CartResponse errorResponse = ApiConfig.handleCartErrorResponse(conn);
        showError(errorResponse.getMessage());
    }

    private void showError(String message) {
        runOnUiThread(() ->
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        );
    }

    private void logResponse(String tag, CartResponse response) {
        if (response != null) {
            Log.d("CartActivity", tag + " - Success: " + response.isSuccess());
            Log.d("CartActivity", tag + " - Result: " + (response.getResult() != null ? response.getResult().toString() : "null"));
        } else {
            Log.d("CartActivity", tag + " - Response is null");
        }
    }
}