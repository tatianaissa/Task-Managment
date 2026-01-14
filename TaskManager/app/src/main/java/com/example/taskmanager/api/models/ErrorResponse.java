package com.example.taskmanager.api.models;

import com.google.gson.annotations.SerializedName;

public class ErrorResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("error")
    private ErrorDetails error;

    @SerializedName("timestamp")
    private String timestamp;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public ErrorDetails getError() {
        return error;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public static class ErrorDetails {
        @SerializedName("code")
        private String code;

        @SerializedName("details")
        private String details;

        public String getCode() {
            return code;
        }

        public String getDetails() {
            return details;
        }
    }
}
