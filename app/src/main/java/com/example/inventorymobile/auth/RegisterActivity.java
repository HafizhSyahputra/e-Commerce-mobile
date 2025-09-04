package com.example.inventorymobile.auth;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import com.example.inventorymobile.API.ApiConfig;
import com.example.inventorymobile.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.Calendar;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText etName, etEmail, etDob, etPhone, etPassword, etConfirmPassword;
    private MaterialButton btnRegister;
    private TextView tvLogin;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initializeViews();
        setupProgressDialog();
        setupClickListeners();
    }

    private void setupProgressDialog() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Mohon tunggu...");
        progressDialog.setCancelable(false);
    }

    private void initializeViews() {
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etDob = findViewById(R.id.et_dob);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        tvLogin = findViewById(R.id.tv_login);

        // Setup DatePicker
        etDob.setOnClickListener(v -> showDatePickerDialog());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Format tanggal
                    String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                            selectedYear, selectedMonth + 1, selectedDay);
                    etDob.setText(selectedDate);
                },
                year, month, day);

        // Set maksimum date ke hari ini
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());

        // Set minimum date (100 tahun ke belakang)
        Calendar minDate = Calendar.getInstance();
        minDate.add(Calendar.YEAR, -100);
        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());

        datePickerDialog.show();
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> performRegister());

        tvLogin.setOnClickListener(v -> {
            finish(); // Kembali ke halaman login
        });
    }

    private void performRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Validasi input
        if (!validateInput(name, email, dob, phone, password, confirmPassword)) {
            return;
        }

        progressDialog.show();
        executeRegisterRequest(name, email, dob, phone, password);
    }

    private boolean validateInput(String name, String email, String dob, String phone,
                                  String password, String confirmPassword) {
        if (name.isEmpty()) {
            etName.setError("Nama tidak boleh kosong");
            etName.requestFocus();
            return false;
        }

        if (email.isEmpty()) {
            etEmail.setError("Email tidak boleh kosong");
            etEmail.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return false;
        }

        if (dob.isEmpty()) {
            etDob.setError("Tanggal lahir tidak boleh kosong");
            etDob.requestFocus();
            return false;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Nomor telepon tidak boleh kosong");
            etPhone.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password tidak boleh kosong");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("Password minimal 6 karakter");
            etPassword.requestFocus();
            return false;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Konfirmasi password tidak boleh kosong");
            etConfirmPassword.requestFocus();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak sama");
            etConfirmPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void executeRegisterRequest(String name, String email, String dob, String phone, String password) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                // Persiapkan request body
                JSONObject jsonRequest = new JSONObject();
                jsonRequest.put("name", name);
                jsonRequest.put("email", email);
                jsonRequest.put("dob", dob);
                jsonRequest.put("phone", phone);
                jsonRequest.put("password", password);

                // Debug log
                Log.d("RegisterActivity", "Request Body: " + jsonRequest.toString());

                // Buat koneksi
                conn = ApiConfig.setupConnection(ApiConfig.REGISTER_URL, "POST", this);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Accept", "application/json");

                // Kirim request
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonRequest.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                // Handle response
                int responseCode = conn.getResponseCode();
                Log.d("RegisterActivity", "Response Code: " + responseCode);

                if (responseCode >= 200 && responseCode < 300) {
                    handleSuccessResponse(conn);
                } else {
                    handleErrorResponse(conn);
                }

            } catch (Exception e) {
                handleError(e);
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    private void handleSuccessResponse(HttpURLConnection conn) throws Exception {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), "utf-8"));
        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        Log.d("RegisterActivity", "Success Response: " + response.toString());

        runOnUiThread(() -> {
            progressDialog.dismiss();
            Toast.makeText(this, "Registrasi berhasil", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void handleErrorResponse(HttpURLConnection conn) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), "utf-8"));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            Log.d("RegisterActivity", "Error Response: " + response.toString());

            JSONObject errorJson = new JSONObject(response.toString());
            String message = errorJson.optString("message", "Terjadi kesalahan");

            runOnUiThread(() -> {
                progressDialog.dismiss();
                showError(message);
            });

        } catch (Exception e) {
            handleError(e);
        }
    }

    private void handleError(Exception e) {
        runOnUiThread(() -> {
            progressDialog.dismiss();
            if (e instanceof IOException) {
                showError("Gagal terhubung ke server");
            } else {
                showError(e.getMessage());
            }
            Log.e("RegisterActivity", "Error: " + e.getMessage());
        });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}