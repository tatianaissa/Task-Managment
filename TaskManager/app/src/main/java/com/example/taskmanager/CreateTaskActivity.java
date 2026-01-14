package com.example.taskmanager;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.taskmanager.api.ApiService;
import com.example.taskmanager.api.RetrofitClient;
import com.example.taskmanager.api.models.CreateTaskRequest;
import com.example.taskmanager.api.models.TasksResponse;
import com.example.taskmanager.api.models.UsersResponse;
import com.example.taskmanager.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateTaskActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etDueDate;
    private Spinner spinnerAssignedTo, spinnerPriority;
    private Button btnCreateTask, btnCancel;
    private SessionManager sessionManager;
    private ApiService apiService;
    private ProgressDialog progressDialog;
    private List<UsersResponse.UserData> userList;
    private Calendar selectedDate;
    private SimpleDateFormat dateFormatter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_task);

        initViews();
        setupPrioritySpinner();
        loadUsers();
        setupClickListeners();
    }

    private void initViews() {
        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        etDueDate = findViewById(R.id.et_due_date);
        spinnerAssignedTo = findViewById(R.id.spinner_assigned_to);
        spinnerPriority = findViewById(R.id.spinner_priority);
        btnCreateTask = findViewById(R.id.btn_create_task);
        btnCancel = findViewById(R.id.btn_cancel);

        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient().create(ApiService.class);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating task...");
        progressDialog.setCancelable(false);

        userList = new ArrayList<>();
        selectedDate = Calendar.getInstance();
        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    }

    private void setupPrioritySpinner() {
        String[] priorities = {"low", "medium", "high"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, priorities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);
        spinnerPriority.setSelection(1); 
    }

    private void loadUsers() {
        Call<UsersResponse> call = apiService.getAllUsers(sessionManager.getAuthToken());
        call.enqueue(new Callback<UsersResponse>() {
            @Override
            public void onResponse(Call<UsersResponse> call, Response<UsersResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UsersResponse usersResponse = response.body();
                    if (usersResponse.isSuccess() && usersResponse.getData() != null) {
                        userList = usersResponse.getData().getUsers();
                        setupUserSpinner();
                    }
                }
            }

            @Override
            public void onFailure(Call<UsersResponse> call, Throwable t) {
                Toast.makeText(CreateTaskActivity.this, "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupUserSpinner() {
        List<String> usernames = new ArrayList<>();
        for (UsersResponse.UserData user : userList) {
            usernames.add(user.getUsername() + " (" + user.getRole() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, usernames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAssignedTo.setAdapter(adapter);
    }

    private void setupClickListeners() {
        etDueDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnCreateTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createTask();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    etDueDate.setText(dateFormatter.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void createTask() {
        etTitle.setError(null);
        etDescription.setError(null);
        etDueDate.setError(null);

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();

        boolean isValid = true;

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Description is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(dueDate)) {
            etDueDate.setError("Due date is required");
            isValid = false;
        }

        if (spinnerAssignedTo.getSelectedItem() == null) {
            Toast.makeText(this, "Please select a user to assign the task", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        int selectedPosition = spinnerAssignedTo.getSelectedItemPosition();
        String assignedToId = userList.get(selectedPosition).getId();

        progressDialog.show();

        CreateTaskRequest request = new CreateTaskRequest(title, description, assignedToId, priority, dueDate);

        Call<TasksResponse> call = apiService.createTask(sessionManager.getAuthToken(), request);
        call.enqueue(new Callback<TasksResponse>() {
            @Override
            public void onResponse(Call<TasksResponse> call, Response<TasksResponse> response) {
                progressDialog.dismiss();

                if (response.isSuccessful() && response.body() != null) {
                    TasksResponse tasksResponse = response.body();
                    if (tasksResponse.isSuccess()) {
                        Toast.makeText(CreateTaskActivity.this, "Task created successfully", Toast.LENGTH_SHORT).show();
                        finish(); 
                    } else {
                        Toast.makeText(CreateTaskActivity.this,
                                tasksResponse.getMessage() != null ? tasksResponse.getMessage() : "Failed to create task",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(CreateTaskActivity.this, "Failed to create task", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TasksResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(CreateTaskActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
