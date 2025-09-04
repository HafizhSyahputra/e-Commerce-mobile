package com.example.inventorymobile.API;

import android.content.Context;
import android.util.Log;

import com.example.inventorymobile.customer.Model.CustomerResponse;
import com.example.inventorymobile.utils.SessionManager;
import com.google.gson.Gson;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiConfig {
    public static final String BASE_URL = "YOUR_BASE_URL";
    public static final String REGISTER_URL = BASE_URL + "/auth/sign-up";
    public static final String PRODUCT_URL = BASE_URL + "/product";
    public static final String CATEGORY_URL = BASE_URL + "/category";

    public static final String CART_URL = BASE_URL + "/cart";

    public static HttpURLConnection setupConnection(String urlString, String method, Context context) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        SessionManager sessionManager = new SessionManager(context);
        String token = sessionManager.getAccessToken();

        conn.setRequestMethod(method);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");

        if (token != null && !token.isEmpty()) {
            conn.setRequestProperty("Authorization", "Bearer " + token);
        }

        return conn;
    }

    public static ApiResponse handleErrorResponse(HttpURLConnection conn) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            JSONObject errorJson = new JSONObject(response.toString());
            String message = errorJson.optString("message", "Unknown error occurred");

            return new ApiResponse(false, message);

        } catch (Exception e) {
            return new ApiResponse(false, "Error: " + e.getMessage());
        }
    }

    public static ApiResponse handleSuccessResponse(HttpURLConnection conn) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            JSONObject jsonResponse = new JSONObject(response.toString());
            String message = jsonResponse.optString("message", "Success");
            Object data = jsonResponse.opt("data");

            return new ApiResponse(true, message, data);

        } catch (Exception e) {
            return new ApiResponse(false, "Error processing response: " + e.getMessage());
        }
    }

    public static CartResponse handleCartSuccessResponse(HttpURLConnection conn) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            String responseStr = response.toString();

            JSONObject jsonResponse = new JSONObject(responseStr);
            JSONObject status = jsonResponse.optJSONObject("status");
            Object result = jsonResponse.opt("result");

            Log.d("ApiConfig", "Parsed response - Status: " + (status != null ? status.toString() : "null"));
            Log.d("ApiConfig", "Parsed response - Result: " + (result != null ? result.toString() : "null"));

            CartResponse cartResponse = new CartResponse(true, status != null ? status.optString("description") : "Success");
            cartResponse.setResult(result);

            return cartResponse;

        } catch (Exception e) {
            Log.e("ApiConfig", "Error processing response", e);
            return new CartResponse(false, "Error processing response: " + e.getMessage());
        }
    }

    public static CartResponse handleCartErrorResponse(HttpURLConnection conn) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            JSONObject errorJson = new JSONObject(response.toString());
            String message = errorJson.optString("message", "Unknown error occurred");

            return new CartResponse(false, message);

        } catch (Exception e) {
            return new CartResponse(false, "Error: " + e.getMessage());
        }
    }

    public static CustomerResponse handleCustomerSuccessResponse(HttpURLConnection conn) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Log raw response
            String responseStr = response.toString();
            Log.d("ApiConfig", "Raw Customer Response: " + responseStr);

            // Parse JSON menggunakan Gson
            Gson gson = new Gson();
            CustomerResponse customerResponse = gson.fromJson(responseStr, CustomerResponse.class);

            // Log parsed response
            Log.d("ApiConfig", "Parsed Customer Response: " + gson.toJson(customerResponse));

            return customerResponse;
        } catch (Exception e) {
            Log.e("ApiConfig", "Error reading customer response", e);
            return null;
        }
    }
}