package com.example.taskmanager;

import androidx.appcompat.app.AppCompatActivity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.taskmanager.api.ApiService;
import com.example.taskmanager.api.RetrofitClient;
import com.example.taskmanager.api.models.AuthResponse;
import com.example.taskmanager.api.models.ErrorResponse;
import com.example.taskmanager.api.models.RegisterRequest;
import com.example.taskmanager.models.User;
import com.example.taskmanager.utils.SessionManager;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignUpActivity extends AppCompatActivity {

    private static final String TAG = "SignUpActivity";
    
    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Spinner spinnerRole;
    private Button btnSignUp;
    private TextView tvLogin;
    private ProgressDialog progressDialog;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        sessionManager = new SessionManager(this);
        
        initViews();
        setupSpinner();
        setupClickListeners();
        
        apiService = RetrofitClient.getApiService();
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        spinnerRole = findViewById(R.id.spinner_role);
        btnSignUp = findViewById(R.id.btn_sign_up);
        tvLogin = findViewById(R.id.tv_login);
        
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating account...");
        progressDialog.setCancelable(false);
    }

    private void setupSpinner() {
        String[] roles = {getString(R.string.role_employee), getString(R.string.role_boss)};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptSignUp();
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
    
    private void attemptSignUp() {
        etUsername.setError(null);
        etEmail.setError(null);
        etPassword.setError(null);
        etConfirmPassword.setError(null);
        
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String roleDisplay = spinnerRole.getSelectedItem().toString();
        
        String role = roleDisplay.equals(getString(R.string.role_boss)) ? "boss" : "employee";
        
        boolean isValid = true;
        
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            isValid = false;
        } else if (username.length() < 3) {
            etUsername.setError("Username must be at least 3 characters");
            isValid = false;
        }
        
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            isValid = false;
        }
        
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            isValid = false;
        }
        
        if (TextUtils.isEmpty(confirmPassword)) {
            etConfirmPassword.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            isValid = false;
        }
        
        if (!isValid) {
            return;
        }
        
        progressDialog.show();
        
        RegisterRequest registerRequest = new RegisterRequest(username, email, password, role);
        
        Call<AuthResponse> call = apiService.register(registerRequest);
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
                        
                        Toast.makeText(SignUpActivity.this, 
                            "Account created successfully! Welcome, " + userData.getUsername() + "!", 
                            Toast.LENGTH_SHORT).show();
                        
                        navigateToHome();
                    } else {
                        Toast.makeText(SignUpActivity.this, 
                            "Registration failed: " + authResponse.getMessage(), 
                            Toast.LENGTH_LONG).show();
                    }
                } else {
                    handleErrorResponse(response);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressDialog.dismiss();
                Log.e(TAG, "Registration failed", t);
                Toast.makeText(SignUpActivity.this, 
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
                    errorMessage = "Registration failed. Please try again.";
                }
                
                Toast.makeText(SignUpActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(SignUpActivity.this, 
                    "Registration failed with code: " + response.code(), 
                    Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing error response", e);
            Toast.makeText(SignUpActivity.this, 
                "Registration failed. Please try again.", 
                Toast.LENGTH_LONG).show();
        }
    }
    
    private void navigateToHome() {
        Intent intent;
        if (sessionManager.isBoss()) {
            intent = new Intent(SignUpActivity.this, BossHomeActivity.class);
        } else {
            intent = new Intent(SignUpActivity.this, EmployeeHomeActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}