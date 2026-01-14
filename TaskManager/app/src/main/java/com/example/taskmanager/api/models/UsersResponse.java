package com.example.taskmanager.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UsersResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private UsersData data;

    @SerializedName("timestamp")
    private String timestamp;

    public boolean isSuccess() {
        return success;
    }

    public UsersData getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public static class UsersData {
        @SerializedName("users")
        private List<UserData> users;

        public List<UserData> getUsers() {
            return users;
        }
    }

    public static class UserData {
        @SerializedName("id")
        private String id;

        @SerializedName("username")
        private String username;

        @SerializedName("email")
        private String email;

        @SerializedName("role")
        private String role;

        public String getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }
    }
}
