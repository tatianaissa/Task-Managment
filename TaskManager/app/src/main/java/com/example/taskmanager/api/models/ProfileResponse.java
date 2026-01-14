package com.example.taskmanager.api.models;

import com.google.gson.annotations.SerializedName;

public class ProfileResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private ProfileData data;

    @SerializedName("timestamp")
    private String timestamp;

    public boolean isSuccess() {
        return success;
    }

    public ProfileData getData() {
        return data;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public static class ProfileData {
        @SerializedName("user")
        private UserInfo user;

        @SerializedName("stats")
        private TaskStats stats;

        public UserInfo getUser() {
            return user;
        }

        public TaskStats getStats() {
            return stats;
        }
    }

    public static class UserInfo {
        @SerializedName("id")
        private String id;

        @SerializedName("username")
        private String username;

        @SerializedName("email")
        private String email;

        @SerializedName("role")
        private String role;

        @SerializedName("profileImage")
        private String profileImage;

        @SerializedName("createdAt")
        private String createdAt;

        @SerializedName("updatedAt")
        private String updatedAt;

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

        public String getProfileImage() {
            return profileImage;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }
    }

    public static class TaskStats {
        @SerializedName("totalTasks")
        private int totalTasks;

        @SerializedName("assigned")
        private int assigned;

        @SerializedName("inProgress")
        private int inProgress;

        @SerializedName("qa")
        private int qa;

        @SerializedName("completed")
        private int completed;

        public int getTotalTasks() {
            return totalTasks;
        }

        public int getAssigned() {
            return assigned;
        }

        public int getInProgress() {
            return inProgress;
        }

        public int getQa() {
            return qa;
        }

        public int getCompleted() {
            return completed;
        }
    }
}
