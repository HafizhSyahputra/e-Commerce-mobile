package com.example.inventorymobile.product;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.inventorymobile.API.ApiConfig;
import com.example.inventorymobile.product.Model.CategoryDTO;
import com.example.inventorymobile.product.Model.ProductDTO;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ProductActivity {
    private static final String TAG = "ProductService";
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final String DUMMY_IMAGE_URL = "https://lh5.googleusercontent.com/proxy/t08n2HuxPfw8OpbutGWjekHAgxfPFv-pZZ5_-uTfhEGK8B5Lp-VN4VjrdxKtr8acgJA93S14m9NdELzjafFfy13b68pQ7zzDiAmn4Xg8LvsTw1jogn_7wStYeOx7ojx5h63Gliw"; // URL gambar dummy

    public interface ProductCallback {
        void onSuccess(List<ProductDTO> products);
        void onError(String message);
    }

    public static void getAllProducts(Context context, ProductCallback callback) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(ApiConfig.PRODUCT_URL + "/get/all");
                conn = ApiConfig.setupConnection(url.toString(), "GET", context);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    // Baca response
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream())
                    );
                    StringBuilder responseBuilder = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        responseBuilder.append(line);
                    }
                    reader.close();

                    String responseString = responseBuilder.toString();
                    Log.d(TAG, "Raw Response: " + responseString); // Log raw response

                    try {
                        JSONObject jsonResponse = new JSONObject(responseString);

                        // Validasi struktur JSON
                        if (!jsonResponse.has("result")) {
                            throw new JSONException("Missing 'result' field in response");
                        }

                        JSONArray productsArray = jsonResponse.getJSONArray("result");
                        List<ProductDTO> products = new ArrayList<>();

                        for (int i = 0; i < productsArray.length(); i++) {
                            try {
                                JSONObject productObj = productsArray.getJSONObject(i);

                                // Parse category dengan safe checking
                                CategoryDTO category = null;
                                if (productObj.has("category") && !productObj.isNull("category")) {
                                    JSONObject categoryObj = productObj.getJSONObject("category");
                                    category = new CategoryDTO(
                                            categoryObj.optInt("id", 0),
                                            categoryObj.optString("name", ""),
                                            categoryObj.optString("description", ""),
                                            categoryObj.optString("created_at", ""),
                                            categoryObj.optString("updated_at", "")
                                    );
                                }

                                String imageUrl = productObj.isNull("image") ?
                                        DUMMY_IMAGE_URL : // Gunakan gambar dummy jika null
                                        productObj.getString("image");

                                 ProductDTO product = new ProductDTO(
                                        productObj.optInt("id", 0),
                                         imageUrl,
                                        productObj.optString("nama_barang", ""),
                                        productObj.optInt("category_id", 0),
                                        category,
                                        productObj.optString("harga_beli", "0"),
                                        productObj.optString("harga_jual", "0"),
                                        productObj.optInt("stock", 0),
                                        productObj.optString("created_at", ""),
                                        productObj.optString("updated_at", "")
                                );

                                products.add(product);
                            } catch (JSONException e) {
                                Log.e(TAG, "Error parsing product at index " + i + ": " + e.getMessage());
                                // Continue to next product instead of failing completely
                            }
                        }

                        mainHandler.post(() -> {
                            if (!products.isEmpty()) {
                                callback.onSuccess(products);
                            } else {
                                callback.onError("No valid products found in response");
                            }
                        });

                    } catch (JSONException e) {
                        Log.e(TAG, "JSON Parsing error: " + e.getMessage());
                        mainHandler.post(() -> callback.onError("Error parsing response: " + e.getMessage()));
                    }

                } else {
                    // Handle non-200 response
                    BufferedReader errorReader = new BufferedReader(
                            new InputStreamReader(conn.getErrorStream())
                    );
                    StringBuilder errorResponse = new StringBuilder();
                    String errorLine;
                    while ((errorLine = errorReader.readLine()) != null) {
                        errorResponse.append(errorLine);
                    }
                    errorReader.close();

                    Log.e(TAG, "Error response: " + errorResponse.toString());
                    mainHandler.post(() -> callback.onError("Server returned error: " + responseCode));
                }

            } catch (IOException e) {
                Log.e(TAG, "Network error: " + e.getMessage());
                mainHandler.post(() -> callback.onError("Network error: " + e.getMessage()));
            } catch (Exception e) {
                Log.e(TAG, "Unexpected error: " + e.getMessage());
                mainHandler.post(() -> callback.onError("Unexpected error: " + e.getMessage()));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    public interface CategoryCallback {
        void onSuccess(List<CategoryDTO> categories);
        void onError(String message);
    }

    public static void getAllCategories(Context context, CategoryCallback callback) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(ApiConfig.CATEGORY_URL);
                conn = ApiConfig.setupConnection(url.toString(), "GET", context);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream())
                    );
                    StringBuilder responseBuilder = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        responseBuilder.append(line);
                    }
                    reader.close();

                    String responseString = responseBuilder.toString();
                    Log.d(TAG, "Raw Category Response: " + responseString);

                    try {
                        JSONObject jsonResponse = new JSONObject(responseString);

                        if (!jsonResponse.has("result")) {
                            throw new JSONException("Missing 'result' field in response");
                        }

                        JSONArray categoriesArray = jsonResponse.getJSONArray("result");
                        List<CategoryDTO> categories = new ArrayList<>();

                        for (int i = 0; i < categoriesArray.length(); i++) {
                            try {
                                JSONObject categoryObj = categoriesArray.getJSONObject(i);

                                CategoryDTO category = new CategoryDTO(
                                        categoryObj.optInt("id", 0),
                                        categoryObj.optString("name", ""),
                                        categoryObj.optString("description", ""),
                                        categoryObj.optString("created_at", ""),
                                        categoryObj.optString("updated_at", "")
                                );

                                categories.add(category);
                            } catch (JSONException e) {
                                Log.e(TAG, "Error parsing category at index " + i + ": " + e.getMessage());
                            }
                        }

                        mainHandler.post(() -> {
                            if (!categories.isEmpty()) {
                                callback.onSuccess(categories);
                            } else {
                                callback.onError("No valid categories found in response");
                            }
                        });

                    } catch (JSONException e) {
                        Log.e(TAG, "JSON Parsing error: " + e.getMessage());
                        mainHandler.post(() -> callback.onError("Error parsing response: " + e.getMessage()));
                    }

                } else {
                    BufferedReader errorReader = new BufferedReader(
                            new InputStreamReader(conn.getErrorStream())
                    );
                    StringBuilder errorResponse = new StringBuilder();
                    String errorLine;
                    while ((errorLine = errorReader.readLine()) != null) {
                        errorResponse.append(errorLine);
                    }
                    errorReader.close();

                    Log.e(TAG, "Error response: " + errorResponse.toString());
                    mainHandler.post(() -> callback.onError("Server returned error: " + responseCode));
                }

            } catch (IOException e) {
                Log.e(TAG, "Network error: " + e.getMessage());
                mainHandler.post(() -> callback.onError("Network error: " + e.getMessage()));
            } catch (Exception e) {
                Log.e(TAG, "Unexpected error: " + e.getMessage());
                mainHandler.post(() -> callback.onError("Unexpected error: " + e.getMessage()));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }
}