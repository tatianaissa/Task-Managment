package com.example.taskmanager;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.taskmanager.api.ApiService;
import com.example.taskmanager.api.RetrofitClient;
import com.example.taskmanager.api.models.ChangePasswordRequest;
import com.example.taskmanager.api.models.ProfileResponse;
import com.example.taskmanager.api.models.UpdateProfileRequest;
import com.example.taskmanager.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {
    
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;
    
    private ImageView ivProfileImage;
    private TextView tvUsername, tvEmail, tvRole;
    private TextView tvTotalTasks, tvAssigned, tvInProgress, tvQa, tvCompleted;
    private Button btnEditProfile, btnChangePassword, btnLogout;
    private CardView statsLayout;
    
    private SessionManager sessionManager;
    private ApiService apiService;
    private ProgressDialog progressDialog;
    
    private String currentProfileImage = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient().create(ApiService.class);
        
        initViews();
        loadProfile();
    }
    
    private void initViews() {
        ivProfileImage = findViewById(R.id.iv_profile_image);
        tvUsername = findViewById(R.id.tv_username);
        tvEmail = findViewById(R.id.tv_email);
        tvRole = findViewById(R.id.tv_role);
        tvTotalTasks = findViewById(R.id.tv_total_tasks);
        tvAssigned = findViewById(R.id.tv_assigned);
        tvInProgress = findViewById(R.id.tv_inprogress);
        tvQa = findViewById(R.id.tv_qa);
        tvCompleted = findViewById(R.id.tv_completed);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnChangePassword = findViewById(R.id.btn_change_password);
        btnLogout = findViewById(R.id.btn_logout);
        statsLayout = findViewById(R.id.stats_layout);
        
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        
        ivProfileImage.setOnClickListener(v -> selectImage());
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnLogout.setOnClickListener(v -> logout());
        
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }
    
    private void loadProfile() {
        progressDialog.show();
        
        Call<ProfileResponse> call = apiService.getProfile(sessionManager.getAuthToken());
        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    ProfileResponse profileResponse = response.body();
                    displayProfile(profileResponse);
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void displayProfile(ProfileResponse profileResponse) {
        ProfileResponse.UserInfo user = profileResponse.getData().getUser();
        ProfileResponse.TaskStats stats = profileResponse.getData().getStats();
        
        tvUsername.setText(user.getUsername());
        tvEmail.setText(user.getEmail());
        tvRole.setText(user.getRole().toUpperCase());
        
        currentProfileImage = user.getProfileImage();
        if (currentProfileImage != null && !currentProfileImage.isEmpty()) {
            loadImageFromBase64(currentProfileImage);
        }
        
        tvTotalTasks.setText(String.valueOf(stats.getTotalTasks()));
        tvAssigned.setText(String.valueOf(stats.getAssigned()));
        tvInProgress.setText(String.valueOf(stats.getInProgress()));
        tvQa.setText(String.valueOf(stats.getQa()));
        tvCompleted.setText(String.valueOf(stats.getCompleted()));
    }
    
    private void selectImage() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        } else {
            openGallery();
        }
    }
    
    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK
                && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                ivProfileImage.setImageBitmap(bitmap);
                
                String base64Image = bitmapToBase64(bitmap);
                uploadProfileImage(base64Image);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.DEFAULT);
    }
    
    private void loadImageFromBase64(String base64String) {
        try {
            String pureBase64 = base64String.substring(base64String.indexOf(",") + 1);
            byte[] decodedString = Base64.decode(pureBase64, Base64.DEFAULT);
            Bitmap decodedBitmap = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            ivProfileImage.setImageBitmap(decodedBitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void uploadProfileImage(String base64Image) {
        progressDialog.setMessage("Uploading image...");
        progressDialog.show();
        
        UpdateProfileRequest request = new UpdateProfileRequest(null, null, base64Image);
        Call<ProfileResponse> call = apiService.updateProfile(sessionManager.getAuthToken(), request);
        
        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, "Profile image updated", Toast.LENGTH_SHORT).show();
                    currentProfileImage = base64Image;
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to update image", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        
        EditText etUsername = dialogView.findViewById(R.id.et_username);
        EditText etEmail = dialogView.findViewById(R.id.et_email);
        
        etUsername.setText(tvUsername.getText().toString());
        etEmail.setText(tvEmail.getText().toString());
        
        builder.setView(dialogView)
                .setTitle("Edit Profile")
                .setPositiveButton("Save", (dialog, which) -> {
                    String username = etUsername.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    
                    if (username.isEmpty() || email.isEmpty()) {
                        Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    updateProfile(username, email);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void updateProfile(String username, String email) {
        progressDialog.setMessage("Updating profile...");
        progressDialog.show();
        
        UpdateProfileRequest request = new UpdateProfileRequest(username, email, null);
        Call<ProfileResponse> call = apiService.updateProfile(sessionManager.getAuthToken(), request);
        
        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    displayProfile(response.body());
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to update profile", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        
        EditText etCurrentPassword = dialogView.findViewById(R.id.et_current_password);
        EditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        EditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);
        
        builder.setView(dialogView)
                .setTitle("Change Password")
                .setPositiveButton("Change", (dialog, which) -> {
                    String currentPassword = etCurrentPassword.getText().toString().trim();
                    String newPassword = etNewPassword.getText().toString().trim();
                    String confirmPassword = etConfirmPassword.getText().toString().trim();
                    
                    if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                        Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (!newPassword.equals(confirmPassword)) {
                        Toast.makeText(this, "New passwords do not match", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (newPassword.length() < 8) {
                        Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    changePassword(currentPassword, newPassword);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void changePassword(String currentPassword, String newPassword) {
        progressDialog.setMessage("Changing password...");
        progressDialog.show();
        
        ChangePasswordRequest request = new ChangePasswordRequest(currentPassword, newPassword);
        Call call = apiService.changePassword(sessionManager.getAuthToken(), request);
        
        call.enqueue(new Callback() {
            @Override
            public void onResponse(Call call, Response response) {
                progressDialog.dismiss();
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, "Password changed successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to change password. Check current password.", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
