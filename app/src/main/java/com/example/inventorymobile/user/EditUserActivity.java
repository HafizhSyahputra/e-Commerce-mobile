package com.example.inventorymobile.user;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.widget.Toast;

import com.example.inventorymobile.R;
import com.example.inventorymobile.customer.CustomerApiService;
import com.example.inventorymobile.customer.Model.CustomerResponse;
import com.example.inventorymobile.customer.Model.CustomerUpdateDto;
import com.example.inventorymobile.databinding.ActivityEditUserBinding;
import com.example.inventorymobile.utils.SessionManager;

public class EditUserActivity extends AppCompatActivity {
    private ActivityEditUserBinding binding;
    private CustomerApiService customerApiService;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditUserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initializeViews();
        loadUserData();
        setupListeners();
    }

    private void initializeViews() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Memuat...");
        progressDialog.setCancelable(false);
    }

    private void loadUserData() {
        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        if (userEmail != null && !userEmail.isEmpty()) {
            progressDialog.show();

            CustomerApiService.getCustomerByEmail(this, userEmail,
                    new CustomerApiService.CustomerApiCallback() {
                        @Override
                        public void onSuccess(CustomerResponse.Result customer) {
                            runOnUiThread(() -> {
                                binding.etName.setText(customer.getCustomerName());
                                binding.etEmail.setText(customer.getEmail());
                                binding.etPhone.setText(customer.getPhone());
                                binding.etAlamat.setText(customer.getAlamat());
                                progressDialog.dismiss();
                            });
                        }

                        @Override
                        public void onError(String message) {
                            runOnUiThread(() -> {
                                Toast.makeText(EditUserActivity.this,
                                        "Error: " + message, Toast.LENGTH_SHORT).show();
                                progressDialog.dismiss();
                            });
                        }
                    });
        }
    }

    private void setupListeners() {
        binding.btnCancel.setOnClickListener(v -> finish());

        binding.btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                updateUserData();
            }
        });
    }

    private boolean validateInput() {
        String name = binding.etName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String alamat = binding.etAlamat.getText().toString().trim();

        if (name.isEmpty()) {
            binding.etName.setError("Nama harus diisi");
            return false;
        }

        if (phone.isEmpty()) {
            binding.etPhone.setError("Nomor telepon harus diisi");
            return false;
        }

        if (alamat.isEmpty()) {
            binding.etAlamat.setError("Alamat harus diisi");
            return false;
        }

        return true;
    }

    private void updateUserData() {
        progressDialog.setMessage("Menyimpan perubahan...");
        progressDialog.show();

        // Create update data
        CustomerUpdateDto updateData = new CustomerUpdateDto(
                binding.etName.getText().toString().trim(),
                binding.etPhone.getText().toString().trim(),
                binding.etAlamat.getText().toString().trim()
        );

        // Get customer ID from session or previous API call
        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        CustomerApiService.getCustomerByEmail(this, userEmail,
                new CustomerApiService.CustomerApiCallback() {
                    @Override
                    public void onSuccess(CustomerResponse.Result customer) {
                        // Update customer data
                        CustomerApiService.updateCustomer(
                                EditUserActivity.this,
                                customer.getId(),
                                updateData,
                                new CustomerApiService.UpdateCustomerCallback() {
                                    @Override
                                    public void onSuccess(CustomerResponse.Result updatedCustomer) {
                                        runOnUiThread(() -> {
                                            Toast.makeText(EditUserActivity.this,
                                                    "Profil berhasil diperbarui",
                                                    Toast.LENGTH_SHORT).show();
                                            progressDialog.dismiss();
                                            setResult(RESULT_OK);
                                            finish();
                                        });
                                    }

                                    @Override
                                    public void onError(String message) {
                                        runOnUiThread(() -> {
                                            Toast.makeText(EditUserActivity.this,
                                                    "Gagal memperbarui profil: " + message,
                                                    Toast.LENGTH_SHORT).show();
                                            progressDialog.dismiss();
                                        });
                                    }
                                });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            Toast.makeText(EditUserActivity.this,
                                    "Error: " + message, Toast.LENGTH_SHORT).show();
                            progressDialog.dismiss();
                        });
                    }
                });
    }
}