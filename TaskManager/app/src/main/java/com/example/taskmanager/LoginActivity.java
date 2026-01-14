package com.example.taskmanager;

import androidx.appcompat.app.AppCompatActivity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.taskmanager.api.ApiService;
import com.example.taskmanager.api.RetrofitClient;
import com.example.taskmanager.api.models.AuthResponse;
import com.example.taskmanager.api.models.ErrorResponse;
import com.example.taskmanager.api.models.LoginRequest;
import com.example.taskmanager.models.User;
import com.example.taskmanager.utils.SessionManager;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvSignUp;
    private ProgressDialog progressDialog;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        sessionManager = new SessionManager(this);
        
        if (sessionManager.isLoggedIn()) {
            navigateToHome();
            return;
        }
        
        setContentView(R.layout.activity_login);

        initViews();
        setupClickListeners();
        
        apiService = RetrofitClient.getApiService();
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvSignUp = findViewById(R.id.tv_sign_up);
        
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Logging in...");
        progressDialog.setCancelable(false);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });
    }
    
    private void attemptLogin() {
        etUsername.setError(null);
        etPassword.setError(null);
        
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        boolean isValid = true;
        
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            isValid = false;
        }
        
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            isValid = false;
        }
        
        if (!isValid) {
            return;
        }
        
        progressDialog.show();
        
        LoginRequest loginRequest = new LoginRequest(username, password);
        
        Call<AuthResponse> call = apiService.login(loginRequest);
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                progressDialog.dismiss();
                
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    
                    if (authResponse.isSuccess() && authResponse.getData() != null) {
                        String token = authResponse.getData().getToken();
                        AuthResponse.UserData userData = authResponse.getData().getUser();
                        
                        User user = new User();
                        user.setId(userData.getId());
                        user.setUsername(userData.getUsername());
                        user.setEmail(userData.getEmail());
                        user.setRole(userData.getRole());
                        
                        sessionManager.saveSession(token, user);
                        
                        Toast.makeText(LoginActivity.this, 
                            "Welcome, " + userData.getUsername() + "!", 
                            Toast.LENGTH_SHORT).show();
                        
                        navigateToHome();
                    } else {
                        Toast.makeText(LoginActivity.this, 
                            "Login failed: " + authResponse.getMessage(), 
                            Toast.LENGTH_LONG).show();
                    }
                } else {
                    handleErrorResponse(response);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressDialog.dismiss();
                Log.e(TAG, "Login failed", t);
                Toast.makeText(LoginActivity.this, 
                    "Network error: " + t.getMessage() + 
                    "\n\nMake sure the server is running on http://localhost:3000", 
                    Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void handleErrorResponse(Response<AuthResponse> response) {
        try {
            if (response.errorBody() != null) {
                String errorBody = response.errorBody().string();
                Gson gson = new Gson();
                ErrorResponse errorResponse = gson.fromJson(errorBody, ErrorResponse.class);
                
                String errorMessage = errorResponse.getMessage();
                if (errorMessage == null || errorMessage.isEmpty()) {
                    errorMessage = "Login failed. Please check your credentials.";
                }
                
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(LoginActivity.this, 
                    "Login failed with code: " + response.code(), 
                    Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing error response", e);
            Toast.makeText(LoginActivity.this, 
                "Login failed. Please try again.", 
                Toast.LENGTH_LONG).show();
        }
    }
    
    private void navigateToHome() {
        Intent intent;
        if (sessionManager.isBoss()) {
            intent = new Intent(LoginActivity.this, BossHomeActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, EmployeeHomeActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}