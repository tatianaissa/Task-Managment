package com.example.taskmanager.api;

import com.example.taskmanager.api.models.AuthResponse;
import com.example.taskmanager.api.models.ChangePasswordRequest;
import com.example.taskmanager.api.models.CreateTaskRequest;
import com.example.taskmanager.api.models.LoginRequest;
import com.example.taskmanager.api.models.ProfileResponse;
import com.example.taskmanager.api.models.RegisterRequest;
import com.example.taskmanager.api.models.TasksResponse;
import com.example.taskmanager.api.models.UpdateProfileRequest;
import com.example.taskmanager.api.models.UpdateTaskStatusRequest;
import com.example.taskmanager.api.models.UsersResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    
    // Authentication endpoints
    @POST("api/v1/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);
    
    @POST("api/v1/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);
    
    @GET("api/v1/auth/me")
    Call<AuthResponse> getCurrentUser(@Header("Authorization") String token);
    
    // User endpoints
    @GET("api/v1/users")
    Call<UsersResponse> getAllUsers(@Header("Authorization") String token);
    
    // Profile endpoints
    @GET("api/v1/users/profile")
    Call<ProfileResponse> getProfile(@Header("Authorization") String token);
    
    @PUT("api/v1/users/profile")
    Call<ProfileResponse> updateProfile(
        @Header("Authorization") String token,
        @Body UpdateProfileRequest request
    );
    
    @POST("api/v1/users/change-password")
    Call<AuthResponse> changePassword(
        @Header("Authorization") String token,
        @Body ChangePasswordRequest request
    );
    
    // Task endpoints
    @GET("api/v1/tasks")
    Call<TasksResponse> getAllTasks(
        @Header("Authorization") String token,
        @Query("status") String status,
        @Query("page") Integer page,
        @Query("limit") Integer limit
    );
    
    @GET("api/v1/tasks/my-tasks")
    Call<TasksResponse> getMyTasks(
        @Header("Authorization") String token,
        @Query("status") String status,
        @Query("page") Integer page,
        @Query("limit") Integer limit
    );
    
    @POST("api/v1/tasks")
    Call<TasksResponse> createTask(
        @Header("Authorization") String token,
        @Body CreateTaskRequest request
    );
    
    @PATCH("api/v1/tasks/{id}/status")
    Call<TasksResponse> updateTaskStatus(
        @Header("Authorization") String token,
        @Path("id") String taskId,
        @Body UpdateTaskStatusRequest request
    );
}
