package com.example.inventorymobile.customer;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.inventorymobile.API.ApiConfig;
import com.example.inventorymobile.API.ApiResponse;
import com.example.inventorymobile.customer.Model.CustomerResponse;
import com.example.inventorymobile.customer.Model.CustomerUpdateDto;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;

public class CustomerApiService {
    private static final String TAG = "CustomerApiService";
    private static final String CUSTOMER_URL = ApiConfig.BASE_URL + "/customer";

    public interface CustomerApiCallback {
        void onSuccess(CustomerResponse.Result customer);
        void onError(String message);
    }

    public static void getCustomerByEmail(Context context, String email, CustomerApiCallback callback) {
        new Thread(() -> {
            try {
                String url = CUSTOMER_URL + "/email/" + email;
                Log.d(TAG, "Fetching URL: " + url);

                HttpURLConnection conn = ApiConfig.setupConnection(url, "GET", context);
                int responseCode = conn.getResponseCode();
                Log.d(TAG, "Response Code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    CustomerResponse response = ApiConfig.handleCustomerSuccessResponse(conn);

                    if (response != null &&
                            response.getStatus() != null &&
                            response.getStatus().getCode() == 200 &&
                            response.getResult() != null) {

                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onSuccess(response.getResult())
                        );
                    } else {
                        String errorMsg = "Data customer tidak valid";
                        Log.e(TAG, errorMsg);
                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onError(errorMsg)
                        );
                    }
                } else {
                    String errorMsg = "Error: " + responseCode;
                    Log.e(TAG, errorMsg);
                    new Handler(Looper.getMainLooper()).post(() ->
                            callback.onError(errorMsg)
                    );
                }

                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Error fetching customer data", e);
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError("Error: " + e.getMessage())
                );
            }
        }).start();
    }

    public interface UpdateAlamatCallback {
        void onSuccess(CustomerResponse.Result customer);
        void onError(String message);
    }

    public static void updateAlamat(Context context, int customerId, String alamat, UpdateAlamatCallback callback) {
        new Thread(() -> {
            try {
                String url = CUSTOMER_URL + "/alamat/" + customerId;
                Log.d(TAG, "Update alamat URL: " + url);

                HttpURLConnection conn = ApiConfig.setupConnection(url, "PUT", context);
                conn.setDoOutput(true);

                // Create JSON body
                JSONObject jsonBody = new JSONObject();
                jsonBody.put("alamat", alamat);

                // Write JSON to connection
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonBody.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "Response Code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    CustomerResponse response = ApiConfig.handleCustomerSuccessResponse(conn);

                    if (response != null &&
                            response.getStatus() != null &&
                            response.getStatus().getCode() == 200 &&
                            response.getResult() != null) {

                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onSuccess(response.getResult())
                        );
                    } else {
                        String errorMsg = "Gagal update alamat";
                        Log.e(TAG, errorMsg);
                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onError(errorMsg)
                        );
                    }
                } else {
                    String errorMsg = "Error: " + responseCode;
                    Log.e(TAG, errorMsg);
                    new Handler(Looper.getMainLooper()).post(() ->
                            callback.onError(errorMsg)
                    );
                }

                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Error updating alamat", e);
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError("Error: " + e.getMessage())
                );
            }
        }).start();
    }

    public interface UpdateCustomerCallback {
        void onSuccess(CustomerResponse.Result customer);
        void onError(String message);
    }

    public static void updateCustomer(Context context, int customerId,
                                      CustomerUpdateDto updateData, UpdateCustomerCallback callback) {
        new Thread(() -> {
            try {
                String url = CUSTOMER_URL + "/" + customerId;
                HttpURLConnection conn = ApiConfig.setupConnection(url, "PUT", context);
                conn.setDoOutput(true);

                // Create JSON request body
                JSONObject jsonBody = new JSONObject();
                jsonBody.put("customer_name", updateData.getCustomerName());
                jsonBody.put("phone", updateData.getPhone());
                jsonBody.put("alamat", updateData.getAlamat());

                // Write to connection
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonBody.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    CustomerResponse response = ApiConfig.handleCustomerSuccessResponse(conn);

                    if (response != null && response.getResult() != null) {
                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onSuccess(response.getResult())
                        );
                    } else {
                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onError("Invalid response format")
                        );
                    }
                } else {
                    ApiResponse errorResponse = ApiConfig.handleErrorResponse(conn);
                    new Handler(Looper.getMainLooper()).post(() ->
                            callback.onError(errorResponse.getMessage())
                    );
                }

                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Error updating customer", e);
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError("Error: " + e.getMessage())
                );
            }
        }).start();
    }
}