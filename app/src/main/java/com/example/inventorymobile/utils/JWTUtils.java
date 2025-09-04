package com.example.inventorymobile.utils;

import org.json.JSONObject;

// JWTUtils.java
public class JWTUtils {
    public static class JWTPayload {
        private String role;
        private String name;
        private String email;
        private Integer sub;


        public JWTPayload(String role, String name, String email, Integer sub) {
            this.role = role;
            this.name = name;
            this.email = email;
            this.sub = sub;

        }

        public String getRole() { return role; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public Integer getSub() { return sub; }

    }

    public static JWTPayload decodeJWT(String token) throws Exception {
        String[] chunks = token.split("\\.");
        String payload = new String(android.util.Base64.decode(chunks[1], android.util.Base64.URL_SAFE));

        JSONObject jsonPayload = new JSONObject(payload);

        return new JWTPayload(
                jsonPayload.getString("role"),
                jsonPayload.getString("name"),
                jsonPayload.getString("email"),
                jsonPayload.getInt("sub")
        );
    }
}