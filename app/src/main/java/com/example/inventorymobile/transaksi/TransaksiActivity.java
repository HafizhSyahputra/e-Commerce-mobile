package com.example.inventorymobile.transaksi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.inventorymobile.SuccesPayment;
import com.example.inventorymobile.customer.CustomerApiService;
import com.example.inventorymobile.customer.Model.CustomerResponse;
import com.example.inventorymobile.databinding.ActivityTransaksiBinding;
import com.example.inventorymobile.transaksi.Adapter.TransaksiAdapter;
import com.example.inventorymobile.transaksi.Model.CreateTransactionRequest;
import com.example.inventorymobile.transaksi.Model.DetailTransaksiDTO;
import com.example.inventorymobile.transaksi.Model.TransactionDetailRequest;
import com.example.inventorymobile.transaksi.Model.TransaksiDTO;
import com.example.inventorymobile.transaksi.Model.TransaksiResponse;
import com.example.inventorymobile.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TransaksiActivity extends AppCompatActivity {
    private ActivityTransaksiBinding binding;
    private TransaksiAdapter adapter;
    private List<TransaksiDTO> transactionItems;
    private NumberFormat currencyFormat;
    private double subtotal;
    private double shipping;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTransaksiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionManager sessionManager = new SessionManager(this);
        Log.d("TransaksiActivity", "Stored Email: " + sessionManager.getUserEmail());

        initializeViews();
        loadTransactionData();
        setupRecyclerView();
        updateTotalPrice();
        fetchCustomerData();
    }

    private void fetchCustomerData() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Memuat data customer...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();
        Log.d("TransaksiActivity", "Fetching data for email: " + userEmail);

        if (userEmail != null && !userEmail.isEmpty()) {
            CustomerApiService.getCustomerByEmail(this, userEmail,
                    new CustomerApiService.CustomerApiCallback() {
                        @Override
                        public void onSuccess(CustomerResponse.Result customer) {
                            progressDialog.dismiss();
                            Log.d("TransaksiActivity", "Customer data received: " +
                                    new Gson().toJson(customer));

                            runOnUiThread(() -> {
                                binding.etNama.setText(customer.getCustomerName());
                                binding.etAlamat.setText(customer.getAlamat() != null ?
                                        customer.getAlamat() : "");

                                binding.etNama.setEnabled(false);
                                binding.etAlamat.setEnabled(true);
                            });
                        }

                        @Override
                        public void onError(String message) {
                            progressDialog.dismiss();
                            Log.e("TransaksiActivity", "Error: " + message);

                            runOnUiThread(() -> {
                                Toast.makeText(TransaksiActivity.this,
                                        message, Toast.LENGTH_SHORT).show();
                                binding.etNama.setEnabled(true);
                                binding.etAlamat.setEnabled(true);
                            });
                        }
                    });
        } else {
            progressDialog.dismiss();
            Log.e("TransaksiActivity", "Email not found in session");
            Toast.makeText(this, "Email tidak ditemukan", Toast.LENGTH_SHORT).show();
            binding.etNama.setEnabled(true);
            binding.etAlamat.setEnabled(true);
        }
    }

    private void initializeViews() {
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        binding.headerSection.setOnClickListener(v -> finish());

        binding.btnBayar.setOnClickListener(v -> handlePayment());
    }

    private void loadTransactionData() {
        SharedPreferences sharedPreferences = getSharedPreferences("TransactionData", MODE_PRIVATE);
        String itemsJson = sharedPreferences.getString("transaction_items", "");
        subtotal = sharedPreferences.getFloat("subtotal", 0);
        shipping = sharedPreferences.getFloat("shipping", 0);

        if (!itemsJson.isEmpty()) {
            Gson gson = new Gson();
            Type listType = new TypeToken<ArrayList<TransaksiDTO>>(){}.getType();
            transactionItems = gson.fromJson(itemsJson, listType);
        } else {
            transactionItems = new ArrayList<>();
        }
    }

    private void setupRecyclerView() {
        adapter = new TransaksiAdapter(transactionItems);
        binding.rvItems.setLayoutManager(new LinearLayoutManager(this));
        binding.rvItems.setAdapter(adapter);
    }

    private void updateTotalPrice() {
        // Update subtotal
        binding.tvSubtotal.setText(currencyFormat.format(subtotal));

        // Update shipping cost
        binding.tvShipping.setText(currencyFormat.format(shipping));

        // Update total
        double total = subtotal + shipping;
        binding.tvTotalBayar.setText(currencyFormat.format(total));
    }


    private void handlePayment() {
        String nama = binding.etNama.getText().toString().trim();
        String alamat = binding.etAlamat.getText().toString().trim();

        if (nama.isEmpty()) {
            binding.etNama.setError("Nama harus diisi");
            return;
        }

        if (alamat.isEmpty()) {
            binding.etAlamat.setError("Alamat harus diisi");
            return;
        }

        // Check if customer exists and needs address update
        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Memproses...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        CustomerApiService.getCustomerByEmail(this, userEmail,
                new CustomerApiService.CustomerApiCallback() {
                    @Override
                    public void onSuccess(CustomerResponse.Result customer) {
                        if (customer.getAlamat() == null ||
                                !customer.getAlamat().equals(alamat)) {

                            CustomerApiService.updateAlamat(
                                    TransaksiActivity.this,
                                    customer.getId(),
                                    alamat,
                                    new CustomerApiService.UpdateAlamatCallback() {
                                        @Override
                                        public void onSuccess(CustomerResponse.Result updatedCustomer) {
                                            progressDialog.dismiss();
                                            proceedWithPayment();
                                        }

                                        @Override
                                        public void onError(String message) {
                                            progressDialog.dismiss();
                                            Toast.makeText(TransaksiActivity.this,
                                                    "Gagal update alamat: " + message,
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        } else {
                            progressDialog.dismiss();
                            proceedWithPayment();
                        }
                    }

                    @Override
                    public void onError(String message) {
                        progressDialog.dismiss();
                        Toast.makeText(TransaksiActivity.this,
                                "Error: " + message,
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void proceedWithPayment() {
        CreateTransactionRequest request = new CreateTransactionRequest();

        request.setId_user(getCurrentUserId());
        request.setTotal_harga(String.format("%.0f", subtotal + shipping));

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC")); // Set timezone ke UTC
        String formattedDate = dateFormat.format(new Date());
        request.setTanggal_pembelian(formattedDate);

         List<DetailTransaksiDTO> details = new ArrayList<>();
        for (TransaksiDTO item : transactionItems) {
            DetailTransaksiDTO detail = new DetailTransaksiDTO();
            detail.setId_barang(item.getId());
            detail.setQuantity(item.getQuantity());
            detail.setSub_total(item.getSub_total());
            details.add(detail);
        }
        request.setDetails(details);

         Gson gson = new Gson();
        String jsonRequest = gson.toJson(request);
        Log.d("TransaksiActivity", "Complete JSON request: " + jsonRequest);

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Memproses transaksi...");
        progressDialog.setCancelable(false);
        progressDialog.show();

         TransaksiApiService.createTransaction(this, request,
                new TransaksiApiService.TransactionCallback() {
                    @Override
                    public void onSuccess(TransaksiResponse response) {
                        progressDialog.dismiss();
                        Log.d("TransaksiActivity", "Transaction success: " + gson.toJson(response));

                         SharedPreferences.Editor editor = getSharedPreferences("TransactionData",
                                MODE_PRIVATE).edit();
                        editor.clear();
                        editor.apply();

                        Intent intent = new Intent(TransaksiActivity.this, SuccesPayment.class);
//                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();

                        new AlertDialog.Builder(TransaksiActivity.this)
                                .setTitle("Transaksi Berhasil")
                                .setMessage("Nomor Transaksi: " + response.getData().getCode())
                                .setPositiveButton("OK", (dialog, which) -> {
                                    finish();
                                })
                                .setCancelable(false)
                                .show();
                    }

                    @Override
                    public void onError(String message) {
                        progressDialog.dismiss();
                        Log.e("TransaksiActivity", "Transaction error: " + message);
                        Toast.makeText(TransaksiActivity.this,
                                "Gagal membuat transaksi: " + message,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private int getCurrentUserId() {
        SessionManager sessionManager = new SessionManager(this);
        return sessionManager.getUserId();
    }
}