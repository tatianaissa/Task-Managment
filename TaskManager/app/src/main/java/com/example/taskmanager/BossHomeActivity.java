package com.example.taskmanager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.taskmanager.adapters.TaskAdapter;
import com.example.taskmanager.api.ApiService;
import com.example.taskmanager.api.RetrofitClient;
import com.example.taskmanager.api.models.TasksResponse;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import com.example.taskmanager.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BossHomeActivity extends AppCompatActivity {

    private Button btnLogout;
    private Button btnProfile;
    private RecyclerView recyclerViewTasks;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabAddTask;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private SessionManager sessionManager;
    private ApiService apiService;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_boss_home);

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadAllTasks();
    }

    private void initViews() {
        btnLogout = findViewById(R.id.btn_logout);
        btnProfile = findViewById(R.id.btn_profile);
        recyclerViewTasks = findViewById(R.id.recycler_view_tasks);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        fabAddTask = findViewById(R.id.fab_add_task);
        
        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient().create(ApiService.class);
        
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading tasks...");
        progressDialog.setCancelable(false);
        
        taskList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(this, taskList, true); 
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(taskAdapter);
    }

    private void setupClickListeners() {
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sessionManager.logout();
                Intent intent = new Intent(BossHomeActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BossHomeActivity.this, ProfileActivity.class);
                startActivity(intent);
            }
        });

        fabAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BossHomeActivity.this, CreateTaskActivity.class);
                startActivity(intent);
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadAllTasks();
            }
        });
    }

    private void loadAllTasks() {
        if (!swipeRefreshLayout.isRefreshing()) {
            progressDialog.show();
        }

        Call<TasksResponse> call = apiService.getAllTasks(
                sessionManager.getAuthToken(),
                null, 
                1,    
                100   
        );

        call.enqueue(new Callback<TasksResponse>() {
            @Override
            public void onResponse(Call<TasksResponse> call, Response<TasksResponse> response) {
                progressDialog.dismiss();
                swipeRefreshLayout.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    TasksResponse tasksResponse = response.body();
                    if (tasksResponse.isSuccess()) {
                        taskList.clear();
                        if (tasksResponse.getData() != null && tasksResponse.getData().getTasks() != null) {
                            for (TasksResponse.TaskData taskData : tasksResponse.getData().getTasks()) {
                                taskList.add(convertToTask(taskData));
                            }
                        }
                        taskAdapter.notifyDataSetChanged();
                        
                        if (taskList.isEmpty()) {
                            Toast.makeText(BossHomeActivity.this, "No tasks found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(BossHomeActivity.this, 
                                tasksResponse.getMessage() != null ? tasksResponse.getMessage() : "Failed to load tasks", 
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(BossHomeActivity.this, "Failed to load tasks", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TasksResponse> call, Throwable t) {
                progressDialog.dismiss();
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(BossHomeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllTasks();
    }

    private Task convertToTask(TasksResponse.TaskData taskData) {
        Task task = new Task();
        task.setId(taskData.getId());
        task.setTitle(taskData.getTitle());
        task.setDescription(taskData.getDescription());
        task.setStatus(taskData.getStatus());
        task.setPriority(taskData.getPriority());
        task.setAssignedDate(taskData.getAssignedDate());
        task.setDueDate(taskData.getDueDate());
        task.setCreatedAt(taskData.getCreatedAt());
        task.setUpdatedAt(taskData.getUpdatedAt());
        
        if (taskData.getAssignedBy() != null) {
            User assignedBy = new User();
            assignedBy.setId(String.valueOf(taskData.getAssignedBy().getId()));
            assignedBy.setUsername(taskData.getAssignedBy().getUsername());
            assignedBy.setEmail(taskData.getAssignedBy().getEmail());
            task.setAssignedBy(assignedBy);
        }
        
        if (taskData.getAssignedTo() != null) {
            User assignedTo = new User();
            assignedTo.setId(String.valueOf(taskData.getAssignedTo().getId()));
            assignedTo.setUsername(taskData.getAssignedTo().getUsername());
            assignedTo.setEmail(taskData.getAssignedTo().getEmail());
            task.setAssignedTo(assignedTo);
        }
        
        return task;
    }
}