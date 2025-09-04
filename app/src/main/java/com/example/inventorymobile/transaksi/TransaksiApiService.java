package com.example.inventorymobile.transaksi;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.inventorymobile.API.ApiConfig;
import com.example.inventorymobile.API.ApiResponse;
import com.example.inventorymobile.transaksi.Model.CreateTransactionRequest;
import com.example.inventorymobile.transaksi.Model.TransaksiResponse;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;

public class TransaksiApiService {
    public interface TransactionCallback {
        void onSuccess(TransaksiResponse response);
        void onError(String message);
    }

    public static void createTransaction(Context context, CreateTransactionRequest request,
                                         TransactionCallback callback) {
        new Thread(() -> {
            try {
                String url = ApiConfig.BASE_URL + "/transactions";
                HttpURLConnection conn = ApiConfig.setupConnection(url, "POST", context);
                conn.setDoOutput(true);


                String jsonRequest = new Gson().toJson(request);

                 try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonRequest.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int responseCode = conn.getResponseCode();
                if (responseCode >= 200 && responseCode < 300) {
                    TransaksiResponse response = handleTransactionResponse(conn);
                    new Handler(Looper.getMainLooper()).post(() -> {
                        callback.onSuccess(response);
                    });
                } else {
                    ApiResponse errorResponse = ApiConfig.handleErrorResponse(conn);
                    new Handler(Looper.getMainLooper()).post(() -> {
                        callback.onError(errorResponse.getMessage());
                    });
                }

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    callback.onError("Error: " + e.getMessage());
                });
            }
        }).start();
    }

    private static TransaksiResponse handleTransactionResponse(HttpURLConnection conn)
            throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();

        return new Gson().fromJson(response.toString(), TransaksiResponse.class);
    }

}