package com.example.taskmanager.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TasksResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private TasksData data;

    @SerializedName("timestamp")
    private String timestamp;

    public boolean isSuccess() {
        return success;
    }

    public TasksData getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public static class TasksData {
        @SerializedName("tasks")
        private List<TaskData> tasks;

        @SerializedName("pagination")
        private Pagination pagination;

        public List<TaskData> getTasks() {
            return tasks;
        }

        public Pagination getPagination() {
            return pagination;
        }
    }

    public static class TaskData {
        @SerializedName("id")
        private String id;

        @SerializedName("title")
        private String title;

        @SerializedName("description")
        private String description;

        @SerializedName("assignedBy")
        private UserInfo assignedBy;

        @SerializedName("assignedTo")
        private UserInfo assignedTo;

        @SerializedName("status")
        private String status;

        @SerializedName("priority")
        private String priority;

        @SerializedName("assignedDate")
        private String assignedDate;

        @SerializedName("dueDate")
        private String dueDate;

        @SerializedName("createdAt")
        private String createdAt;

        @SerializedName("updatedAt")
        private String updatedAt;

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public UserInfo getAssignedBy() {
            return assignedBy;
        }

        public UserInfo getAssignedTo() {
            return assignedTo;
        }

        public String getStatus() {
            return status;
        }

        public String getPriority() {
            return priority;
        }

        public String getAssignedDate() {
            return assignedDate;
        }

        public String getDueDate() {
            return dueDate;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }
    }

    public static class UserInfo {
        @SerializedName("id")
        private String id;

        @SerializedName("username")
        private String username;

        @SerializedName("email")
        private String email;

        public String getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }
    }

    public static class Pagination {
        @SerializedName("page")
        private int page;

        @SerializedName("limit")
        private int limit;

        @SerializedName("total")
        private int total;

        @SerializedName("totalPages")
        private int totalPages;

        public int getPage() {
            return page;
        }

        public int getLimit() {
            return limit;
        }

        public int getTotal() {
            return total;
        }

        public int getTotalPages() {
            return totalPages;
        }
    }
}
