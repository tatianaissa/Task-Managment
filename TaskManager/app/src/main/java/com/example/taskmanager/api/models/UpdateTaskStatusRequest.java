package com.example.taskmanager.api.models;

import com.google.gson.annotations.SerializedName;

public class UpdateTaskStatusRequest {
    @SerializedName("status")
    private String status;

    public UpdateTaskStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
