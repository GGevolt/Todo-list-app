package com.example.todolist.dao;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.todolist.models.Todo;

import java.util.List;


@Dao
public interface TodoDao {
    @Insert
    void insertTodo(Todo todo);
    @Query("UPDATE todo SET isCompleted = :isCompleted WHERE todo_id = :todoId")
    void updateIsCompleted(long todoId, boolean isCompleted);
    @Update
    void updateTodo(Todo todo);
    @Delete
    void delete(Todo todo);
    @Query("SELECT * FROM todo WHERE todo_id = :id")
    Todo getTodo(long id);
    @Query("SELECT * FROM todo WHERE dueDate < strftime('%Y/%m/%d', datetime('now', 'localtime')) ORDER BY strftime('%H:%M', time) ASC")
    List<Todo> getPastTodo();
    @Query("SELECT * FROM todo WHERE dueDate = strftime('%Y/%m/%d', datetime('now', 'localtime')) ORDER BY strftime('%H:%M', time) ASC")
    List<Todo> getTodayTodo();
    @Query("SELECT * FROM todo WHERE dueDate = strftime('%Y/%m/%d', datetime('now', '+1 day', 'localtime')) ORDER BY strftime('%H:%M', time) ASC")
    List<Todo> getTomorrowTodo();
    @Query("SELECT * FROM todo WHERE dueDate > strftime('%Y/%m/%d', datetime('now', '+1 day', 'localtime')) ORDER BY dueDate ASC, strftime('%H:%M', time) ASC")
    List<Todo> getFutureTodos();
}
