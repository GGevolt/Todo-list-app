package com.example.todolist.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;
import androidx.room.Room;

import com.example.todolist.R;
import com.example.todolist.database.AppDataBase;
import com.example.todolist.models.Todo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateEditActivity extends AppCompatActivity {
    private AppDataBase appDataBase;
    private Todo todo;
    ImageButton back_btn;
    TextView headerTitle;
    TextView dateText;
    TextView timeText;
    Button add_edit_btn;
    EditText titleText;
    EditText descriptionText;
    CheckBox isCompleteCheck;
    String date = "";
    String time = "";
    String title= "";
    String description= "";
    Boolean isComplete = false;
    long todoId = -1L;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_edit);
        back_btn = findViewById(R.id.back_btn);
        dateText = findViewById(R.id.date_text);
        timeText = findViewById(R.id.time_text);
        add_edit_btn = findViewById(R.id.add_btn);
        titleText = findViewById(R.id.title);
        descriptionText = findViewById(R.id.description);
        isCompleteCheck = findViewById(R.id.isComplete);
        headerTitle = findViewById(R.id.headerTitle);
        appDataBase = Room
                    .databaseBuilder(getApplicationContext(), AppDataBase.class, "sqlite_todo_db")
                    .build();
        todoId = getIntent().getLongExtra("todoId", -1L);
        populateForm(todoId);
        handleClick();
    }
    private void populateForm(long todoId){
        if(todoId != -1L) {
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                todo = appDataBase.todoDao().getTodo(todoId);
                runOnUiThread(() -> {
                    titleText.setText(todo.title);
                    dateText.setText(todo.dueDate);
                    timeText.setText(todo.time);
                    descriptionText.setText(todo.todoDescription);
                    isCompleteCheck.setChecked(todo.isCompleted);
                    title = todo.title;
                    date = todo.dueDate;
                    time = todo.time;
                    description = todo.todoDescription;
                    isComplete = todo.isCompleted;
                    add_edit_btn.setText(R.string.edit);
                    headerTitle.setText(R.string.edit_todo);
                });
            });
        }else {
            todo = new Todo();
        }
    }
    private void handleClick(){
        back_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(CreateEditActivity.this, MainActivity.class));
            }
        });
        dateText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DialogFragment newFragment = new DatePickerFragment();
                newFragment.show(getSupportFragmentManager(), "datePicker");
            }
        });
        timeText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DialogFragment newFragment = new TimePickerFragment();
                newFragment.show(getSupportFragmentManager(), "timePicker");
            }
        });
        add_edit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validate();
            }
        });
        isCompleteCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isComplete = isChecked;
        });
    }
    public static class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {
        @NonNull
        @Override
        public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
            LocalDate local = LocalDate.now();
            int year = local.getYear();
            int month = local.getMonthValue() -1;
            int day = local.getDayOfMonth();
            DatePickerDialog dialog = new DatePickerDialog(getActivity(), this, year, month, day);
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            return dialog;
        }

        @Override
        public void onDateSet(DatePicker datePicker, int year, int month, int day) {
            LocalDate dueDate = LocalDate.of(year, month + 1, day);
            ((CreateEditActivity) getActivity()).updateDueDate(dueDate);
        }
    }
    private void updateDueDate(LocalDate dueDate){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.getDefault());
        String formattedDate = dueDate.format(formatter);
        dateText.setText(formattedDate);
        date = formattedDate;
    }
    public static class TimePickerFragment extends DialogFragment implements TimePickerDialog.OnTimeSetListener {
        @NonNull
        @Override
        public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
            final Calendar c = Calendar.getInstance();
            int hour = c.get(Calendar.HOUR_OF_DAY);
            int minute = c.get(Calendar.MINUTE);
            return new TimePickerDialog(getActivity(), this, hour, minute, DateFormat.is24HourFormat(getActivity()));
        }

        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
            ((CreateEditActivity) getActivity()).updateDueTime(hourOfDay, minute);
        }
    }
    private void updateDueTime( int hourOfDay, int minute){
        String timeString = String.format(Locale.US,"%02d:%02d", hourOfDay, minute);
        timeText.setText(timeString);
        time = timeString;
    }

    public void validate(){
        title = titleText.getText().toString();
        description = descriptionText.getText().toString();
        ArrayList<String> errorMessage = new ArrayList<>();
        if(title.isEmpty()){
            errorMessage.add("The title is missing!");
        }
        if(date.isEmpty()){
            errorMessage.add("The due date is missing!");
        }
        if(time.isEmpty()){
            errorMessage.add("The time is missing!");
        }
        if(!date.isEmpty() && !time.isEmpty()) {
            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalDate selectedDate;
            LocalTime selectedTime;
            try {
                selectedDate = LocalDate.parse(date, dateFormatter);
                selectedTime = LocalTime.parse(time, timeFormatter);
                LocalDateTime selectedDateTime = LocalDateTime.of(selectedDate, selectedTime);
                LocalDateTime currentDateTime = LocalDateTime.of(currentDate, currentTime);
                if (!selectedDateTime.isAfter(currentDateTime)) {
                    errorMessage.add("The selected date and time must be in the future!");
                }
            } catch (DateTimeParseException e) {
                errorMessage.add("Invalid date or time format!");
                return;
            }
        }
        if(!errorMessage.isEmpty()){
            StringBuilder sb = new StringBuilder();
            for (String message : errorMessage) {
                sb.append(message).append("\n");
            }
            String errorString = sb.toString();
            displayAlert(errorString);
            return;
        }
        saveToDatabase();
    }

    public void displayAlert(String value){
        new AlertDialog.Builder(this)
                .setMessage(value)
                .setNeutralButton("Back", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                    }
                })
                .show();
    }

    private void saveToDatabase(){
        todo.title = title;
        todo.dueDate = date;
        todo.time = time;
        todo.todoDescription = description;
        todo.isCompleted = isComplete;
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            if(todoId == -1L) {
                appDataBase.todoDao().insertTodo(todo);
            }else{
                appDataBase.todoDao().updateTodo(todo);
            }
            runOnUiThread(() -> {
                Intent intent = new Intent(CreateEditActivity.this, MainActivity.class);
                startActivity(intent);
            });
        });
    }
}
