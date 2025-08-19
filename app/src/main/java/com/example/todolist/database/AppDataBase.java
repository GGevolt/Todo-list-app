package com.example.todolist.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.todolist.dao.TodoDao;
import com.example.todolist.models.Todo;


@Database(entities = {Todo.class}, version = 1)
public abstract class AppDataBase extends RoomDatabase {
    public abstract TodoDao todoDao();
}
