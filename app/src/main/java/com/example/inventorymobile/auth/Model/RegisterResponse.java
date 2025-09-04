package com.example.inventorymobile.auth.Model;

public class RegisterResponse {
    private Status status;
    private Result result;

    public static class Status {
        private int code;
        private String description;
        // Getter dan Setter
    }

    public static class Result {
        private User user;
        private String access_token;
        private String refresh_token;

        public static class User {
            private int id;
            private String name;
            private String email;
            // Getter dan Setter
        }

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }

        public String getAccess_token() {
            return access_token;
        }

        public void setAccess_token(String access_token) {
            this.access_token = access_token;
        }

        public String getRefresh_token() {
            return refresh_token;
        }

        public void setRefresh_token(String refresh_token) {
            this.refresh_token = refresh_token;
        }
     }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }
    // Getter dan Setter
}