package com.example.todolist.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.todolist.R;
import com.example.todolist.activities.CreateEditActivity;
import com.example.todolist.database.AppDataBase;
import com.example.todolist.models.Todo;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {
    private final List<Todo> todos;
    private final Context context;

    public TodoAdapter(List<Todo> todos ,Context context) {
        this.todos = todos;
        this.context = context;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.todo_card, parent, false);
        return new TodoViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        AppDataBase appDataBase = Room
                .databaseBuilder(context.getApplicationContext(), AppDataBase.class, "sqlite_todo_db")
                .build();
        Todo todo = todos.get(position);
        holder.todoTitle.setText(todo.title);
        holder.dateTime.setText("Due time: " + todo.dueDate + " - "+ todo.time);
        holder.isDone.setChecked(todo.isCompleted);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, CreateEditActivity.class);
                intent.putExtra("todoId", todo.todo_id);
                context.startActivity(intent);
            }
        });
        holder.isDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                appDataBase.todoDao().updateIsCompleted(todo.todo_id, isChecked);
            });
        });
        holder.deleteTodoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ExecutorService executor = Executors.newSingleThreadExecutor();
                int currentPosition = holder.getAdapterPosition();
                executor.execute(() -> {
                    appDataBase.todoDao().delete(todo);
                    AppCompatActivity activity = (AppCompatActivity) context;
                    activity.runOnUiThread(() -> {
                        if (currentPosition != RecyclerView.NO_POSITION) {
                            todos.remove(currentPosition);
                            notifyItemRemoved(currentPosition);
                        }
                    });
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return todos.size();
    }

    public static class TodoViewHolder extends RecyclerView.ViewHolder {
        TextView todoTitle, dateTime;
        CheckBox isDone;
        ImageButton deleteTodoBtn;

        public TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            todoTitle = itemView.findViewById(R.id.todoTitle);
            dateTime = itemView.findViewById(R.id.dateTime);
            isDone = itemView.findViewById(R.id.isDone);
            deleteTodoBtn = itemView.findViewById(R.id.deleteTodo);
        }
    }
}
