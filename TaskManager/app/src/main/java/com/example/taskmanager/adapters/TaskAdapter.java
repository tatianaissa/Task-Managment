package com.example.taskmanager.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.api.ApiService;
import com.example.taskmanager.api.RetrofitClient;
import com.example.taskmanager.api.models.TasksResponse;
import com.example.taskmanager.api.models.UpdateTaskStatusRequest;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private Context context;
    private List<Task> tasks;
    private boolean isBossView;
    private SessionManager sessionManager;
    private ApiService apiService;

    public TaskAdapter(Context context, List<Task> tasks, boolean isBossView) {
        this.context = context;
        this.tasks = tasks;
        this.isBossView = isBossView;
        this.sessionManager = new SessionManager(context);
        this.apiService = RetrofitClient.getClient().create(ApiService.class);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.bind(task, position);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    private void showStatusUpdateDialog(Task task, int position) {
        String[] statuses = {"assigned", "inprogress", "qa", "completed"};
        String[] displayStatuses = {"Assigned", "In Progress", "QA", "Completed"};
        
        int currentStatusIndex = 0;
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equalsIgnoreCase(task.getStatus())) {
                currentStatusIndex = i;
                break;
            }
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Update Task Status");
        builder.setSingleChoiceItems(displayStatuses, currentStatusIndex, (dialog, which) -> {
            String newStatus = statuses[which];
            if (!newStatus.equalsIgnoreCase(task.getStatus())) {
                updateTaskStatus(task.getId(), newStatus, position);
            }
            dialog.dismiss();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateTaskStatus(String taskId, String newStatus, int position) {
        UpdateTaskStatusRequest request = new UpdateTaskStatusRequest(newStatus);
        
        Call<TasksResponse> call = apiService.updateTaskStatus(
                sessionManager.getAuthToken(),
                taskId,
                request
        );
        
        call.enqueue(new Callback<TasksResponse>() {
            @Override
            public void onResponse(Call<TasksResponse> call, Response<TasksResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TasksResponse tasksResponse = response.body();
                    if (tasksResponse.isSuccess()) {
                        tasks.get(position).setStatus(newStatus);
                        notifyItemChanged(position);
                        Toast.makeText(context, "Status updated successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, 
                                tasksResponse.getMessage() != null ? tasksResponse.getMessage() : "Failed to update status", 
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TasksResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String capitalizeFirstLetter(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    private String formatDate(String dateString) {
        if (dateString != null && dateString.length() >= 10) {
            return dateString.substring(0, 10);
        }
        return dateString;
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private CardView cardTask;
        private TextView tvTitle, tvDescription, tvAssignedBy, tvAssignedTo, tvDueDate, tvPriority, tvStatus;
        private Button btnMoveNext;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTask = itemView.findViewById(R.id.card_task);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvAssignedBy = itemView.findViewById(R.id.tv_assigned_by);
            tvAssignedTo = itemView.findViewById(R.id.tv_assigned_to);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
            tvPriority = itemView.findViewById(R.id.tv_priority);
            tvStatus = itemView.findViewById(R.id.tv_status);
            btnMoveNext = itemView.findViewById(R.id.btn_move_next);
        }

        public void bind(Task task, int position) {
            tvTitle.setText(task.getTitle());
            tvDescription.setText(task.getDescription());
            
            // Handle User objects
            if (task.getAssignedBy() != null) {
                tvAssignedBy.setText("Assigned by: " + task.getAssignedBy().getUsername());
            } else {
                tvAssignedBy.setText("Assigned by: Unknown");
            }
            
            if (task.getAssignedTo() != null) {
                tvAssignedTo.setText("Assigned to: " + task.getAssignedTo().getUsername());
            } else {
                tvAssignedTo.setText("Assigned to: Unknown");
            }
            
            // Handle date string
            if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
                tvDueDate.setText("Due: " + formatDate(task.getDueDate()));
            } else {
                tvDueDate.setText("Due: Not set");
            }
            
            tvPriority.setText(task.getPriority().toUpperCase());
            tvStatus.setText("Status: " + capitalizeFirstLetter(task.getStatus()));

            int priorityColor;
            switch (task.getPriority().toLowerCase()) {
                case "high":
                    priorityColor = itemView.getContext().getResources().getColor(android.R.color.holo_red_dark);
                    break;
                case "medium":
                    priorityColor = itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark);
                    break;
                default:
                    priorityColor = itemView.getContext().getResources().getColor(android.R.color.holo_green_dark);
                    break;
            }
            tvPriority.setTextColor(priorityColor);

            // Show status update button only for employees
            if (!isBossView) {
                btnMoveNext.setVisibility(View.VISIBLE);
                btnMoveNext.setText("Update Status");
                btnMoveNext.setOnClickListener(v -> showStatusUpdateDialog(task, position));
            } else {
                btnMoveNext.setVisibility(View.GONE);
            }
        }
    }
}