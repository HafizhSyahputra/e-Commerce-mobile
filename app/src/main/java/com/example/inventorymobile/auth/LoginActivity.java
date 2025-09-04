package com.example.inventorymobile.auth;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.inventorymobile.API.ApiConfig;
import com.example.inventorymobile.MainActivity;
import com.example.inventorymobile.R;
import com.example.inventorymobile.utils.SessionManager;
import com.example.inventorymobile.auth.Model.LoginRequest;
import com.example.inventorymobile.auth.Model.LoginResponse;
import com.example.inventorymobile.utils.JWTUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private ProgressDialog progressDialog;
    private SessionManager sessionManager;
    private TextView tvRegister;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        initializeViews();
        setupProgressDialog();
        setupClickListeners();
    }


    private void initializeViews() {
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        ImageView ivLogo = findViewById(R.id.iv_illustration);
        tvRegister = findViewById(R.id.tv_register);

         Glide.with(this)
                .load(R.drawable.ic_logo_compact)
                .override(300, 300)
                .centerInside()
                .into(ivLogo);
    }

    private void setupProgressDialog() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Mohon tunggu...");
        progressDialog.setCancelable(false);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> performLogin());
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validasi input
        if (!validateInput(email, password)) {
            return;
        }

        progressDialog.show();
        executeLoginRequest(email, password);
    }

    private boolean validateInput(String email, String password) {
        if (email.isEmpty()) {
            etEmail.setError("Email tidak boleh kosong");
            return false;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password tidak boleh kosong");
            return false;
        }

        return true;
    }

    private void setupConnection(HttpURLConnection conn) throws ProtocolException {
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
    }

    private void sendRequest(HttpURLConnection conn, String jsonRequest) throws IOException {
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonRequest.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
    }

    private String readResponse(HttpURLConnection conn) throws IOException {
        StringBuilder response = new StringBuilder();
        int responseCode = conn.getResponseCode();

         InputStream inputStream = responseCode >= 400
                ? conn.getErrorStream()
                : conn.getInputStream();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(inputStream, "utf-8"))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
        }
        return response.toString();
    }

    private void handleResponse(String responseString) {
        runOnUiThread(() -> {
            progressDialog.dismiss();
            try {
                Gson gson = new Gson();
                LoginResponse loginResponse = gson.fromJson(responseString, LoginResponse.class);

                 if (loginResponse.getStatus() != null) {
                    if (loginResponse.getStatus().getCode() == 201) {
                        handleSuccessfulLogin(loginResponse);
                    } else {
                         showError(loginResponse.getStatus().getDescription());
                    }
                } else {
                    showError("Format response tidak valid");
                }
            } catch (Exception e) {
                showError("Terjadi kesalahan saat memproses response");
                Log.e("LoginActivity", "Error parsing JSON: " + e.getMessage());
            }
        });
    }

    private void executeLoginRequest(String email, String password) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                 LoginRequest loginRequest = new LoginRequest(email, password);
                String jsonRequest = new Gson().toJson(loginRequest);

                 URL url = new URL(ApiConfig.BASE_URL + "/auth/sign-in");
                conn = (HttpURLConnection) url.openConnection();
                setupConnection(conn);

                 sendRequest(conn, jsonRequest);

                 String responseString = readResponse(conn);

                 handleResponse(responseString);

            } catch (Exception e) {
                handleError(e);
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    private void handleError(Exception e) {
        runOnUiThread(() -> {
            progressDialog.dismiss();
            if (e instanceof IOException) {
                showError("Gagal terhubung ke server");
            } else {
                showError(e.getMessage());
            }
            Log.e("LoginActivity", "Network error: " + e.getMessage());
        });
    }

    private void handleSuccessfulLogin(LoginResponse loginResponse) {
        try {
            String token = loginResponse.getResult().getAccess_token();
            JWTUtils.JWTPayload payload = JWTUtils.decodeJWT(token);

            sessionManager.saveAuthToken(
                    loginResponse.getResult().getAccess_token(),
                    loginResponse.getResult().getRefresh_token(),
                    payload.getRole(),
                    payload.getName(),
                    payload.getSub(),
                    payload.getEmail()
            );

            Toast.makeText(this, "Login berhasil", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e("LoginActivity", "Error decoding token: " + e.getMessage());
            showError("Terjadi kesalahan saat memproses token");
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}

