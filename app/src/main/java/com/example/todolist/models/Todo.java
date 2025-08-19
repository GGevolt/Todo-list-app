package com.example.todolist.models;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "todo")
public class Todo {
    @PrimaryKey(autoGenerate = true)
    public long todo_id;
    public String title;
    public String time;
    public String todoDescription;
    public String dueDate;
    public boolean isCompleted;
}
