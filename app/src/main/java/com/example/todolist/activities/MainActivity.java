package com.example.todolist.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.todolist.R;
import com.example.todolist.adapters.TodoAdapter;
import com.example.todolist.database.AppDataBase;
import com.example.todolist.models.Todo;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private AppDataBase appDataBase;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        FloatingActionButton addTask = findViewById(R.id.addNewTask);
        addTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, CreateEditActivity.class));
            }
        });
        appDataBase = Room
                .databaseBuilder(getApplicationContext(), AppDataBase.class, "sqlite_todo_db")
                .build();
        displayTodos();
    }
    private void displayTodos(){
        RecyclerView TodayRecyclerView = findViewById(R.id.todayRecyclerView);
        RecyclerView TomorrowRecyclerView = findViewById(R.id.tomorrowRecyclerView);
        RecyclerView FutureRecyclerView = findViewById(R.id.futureRecyclerView);
        RecyclerView PastRecyclerView = findViewById(R.id.pastRecyclerView);
        TodayRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        TomorrowRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        FutureRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        PastRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            List<Todo> todayTodos = appDataBase.todoDao().getTodayTodo();
            List<Todo> tomorrowTodos = appDataBase.todoDao().getTomorrowTodo();
            List<Todo> futureTodos = appDataBase.todoDao().getFutureTodos();
            List<Todo> pastTodos = appDataBase.todoDao().getPastTodo();
            runOnUiThread(() -> {
                TodayRecyclerView.setAdapter(new TodoAdapter(todayTodos, MainActivity.this));
                TomorrowRecyclerView.setAdapter(new TodoAdapter(tomorrowTodos, MainActivity.this));
                FutureRecyclerView.setAdapter(new TodoAdapter(futureTodos, MainActivity.this));
                PastRecyclerView.setAdapter(new TodoAdapter(pastTodos, MainActivity.this));
            });
        });
    }
}