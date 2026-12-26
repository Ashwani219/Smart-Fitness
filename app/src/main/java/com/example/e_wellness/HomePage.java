package com.example.e_wellness;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.fitness.Fitness;
import com.google.android.gms.fitness.FitnessOptions;
import com.google.android.gms.fitness.data.DataSet;
import com.google.android.gms.fitness.data.DataType;
import com.google.android.gms.fitness.data.Field;
import com.google.android.gms.fitness.request.DataReadRequest;
import com.google.android.gms.fitness.result.DataReadResponse;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class HomePage extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "HomePage";
    private static final int GOOGLE_FIT_PERMISSIONS_REQUEST_CODE = 1001;

    FloatingActionButton add_btn, glucose_btn, medical_record_btn, blood_pressure_btn;
    boolean isMenu_open = false;
    float traslationY = 100f;
    OvershootInterpolator interpolator = new OvershootInterpolator();

    ProgressBar circular_pro;
    TextView status;
    Button step_counter, calories, heartrate, oxygen;

    int progressStatus = 0;
    Handler handler = new Handler(android.os.Looper.getMainLooper());

    // Health data values
    int stepCount = 0;
    float caloriesCount = 0;
    float heartRateCount = 0;
    int oxygenCount = 0;

    // Google Fit options
    FitnessOptions fitnessOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);
        findViewById(R.id.cardView2).setOnClickListener(view ->
                startActivity(new Intent(this, PredictAsthma.class)));

        circular_pro = findViewById(R.id.progress_bar);
        status = findViewById(R.id.text_view_progress);

        step_counter = findViewById(R.id.steps);
        calories = findViewById(R.id.calories);
        heartrate = findViewById(R.id.heartrate);
        oxygen = findViewById(R.id.oxygen);

        initFAB();

        // Define what data we want from Google Fit
        fitnessOptions = FitnessOptions.builder()
                .addDataType(DataType.TYPE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
                .addDataType(DataType.TYPE_CALORIES_EXPENDED, FitnessOptions.ACCESS_READ)
                .addDataType(DataType.TYPE_HEART_RATE_BPM, FitnessOptions.ACCESS_READ)
                .build();

        // Check if we already have Google Fit permission
        GoogleSignInAccount account = GoogleSignIn.getAccountForExtension(this, fitnessOptions);

        if (!GoogleSignIn.hasPermissions(account, fitnessOptions)) {
            // Ask for Google Fit permissions
            GoogleSignIn.requestPermissions(
                    this,
                    GOOGLE_FIT_PERMISSIONS_REQUEST_CODE,
                    account,
                    fitnessOptions
            );
        } else {
            // Already have permissions, read data
            readAllFitnessData();
        }

        // Button click listeners
        step_counter.setOnClickListener(v -> animateProgress(stepCount));
        calories.setOnClickListener(v -> animateProgress((int) caloriesCount));
        heartrate.setOnClickListener(v -> animateProgress((int) heartRateCount));
        oxygen.setOnClickListener(v -> animateProgress(oxygenCount));

        // Bottom Navigation
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.homepage);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.chatbot) {
                startActivity(new Intent(this, Chatbot.class));
                return true;
            } else if (id == R.id.profile) {
                startActivity(new Intent(this, Profile.class));
                return true;
            }
            return true;
        });
    }

    // ==============================
    // HANDLE PERMISSION RESULT
    // ==============================

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                // Permission granted, now read data
                readAllFitnessData();
            } else {
                status.setText("Google Fit permission denied!");
            }
        }
    }

    // ==============================
    // READ ALL FITNESS DATA
    // ==============================

    private void readAllFitnessData() {
        readSteps();
        readCalories();
        readHeartRate();
    }

    private void readSteps() {
        // Get today's start and end time
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        long endTime = cal.getTimeInMillis();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        long startTime = cal.getTimeInMillis();

        GoogleSignInAccount account = GoogleSignIn.getAccountForExtension(this, fitnessOptions);

        Fitness.getHistoryClient(this, account)
                .readDailyTotal(DataType.TYPE_STEP_COUNT_DELTA)
                .addOnSuccessListener(dataSet -> {
                    if (!dataSet.isEmpty()) {
                        stepCount = dataSet.getDataPoints().get(0)
                                .getValue(Field.FIELD_STEPS).asInt();
                    }
                    step_counter.setText("Steps\n" + stepCount);
                    status.setText(String.valueOf(stepCount));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Steps read failed", e);
                    step_counter.setText("Steps\nN/A");
                });
    }

    private void readCalories() {
        GoogleSignInAccount account = GoogleSignIn.getAccountForExtension(this, fitnessOptions);

        Fitness.getHistoryClient(this, account)
                .readDailyTotal(DataType.TYPE_CALORIES_EXPENDED)
                .addOnSuccessListener(dataSet -> {
                    if (!dataSet.isEmpty()) {
                        caloriesCount = dataSet.getDataPoints().get(0)
                                .getValue(Field.FIELD_CALORIES).asFloat();
                    }
                    calories.setText("Calories\n" + (int) caloriesCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Calories read failed", e);
                    calories.setText("Calories\nN/A");
                });
    }

    private void readHeartRate() {
        Calendar cal = Calendar.getInstance();
        long endTime = cal.getTimeInMillis();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        long startTime = cal.getTimeInMillis();

        DataReadRequest readRequest = new DataReadRequest.Builder()
                .read(DataType.TYPE_HEART_RATE_BPM)
                .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
                .setLimit(1)
                .build();

        GoogleSignInAccount account = GoogleSignIn.getAccountForExtension(this, fitnessOptions);

        Fitness.getHistoryClient(this, account)
                .readData(readRequest)
                .addOnSuccessListener(response -> {
                    DataSet dataSet = response.getDataSet(DataType.TYPE_HEART_RATE_BPM);
                    if (!dataSet.isEmpty()) {
                        heartRateCount = dataSet.getDataPoints().get(0)
                                .getValue(Field.FIELD_BPM).asFloat();
                    }
                    heartrate.setText("Heart Rate\n" + (int) heartRateCount + " bpm");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Heart rate read failed", e);
                    heartrate.setText("Heart Rate\nN/A");
                });
    }

    // ==============================
    // PROGRESS BAR ANIMATION
    // ==============================

    private void animateProgress(int value) {
        circular_pro.setProgress(0);
        status.setText(String.valueOf(value));
        progressStatus = 0;

        new Thread(() -> {
            while (progressStatus < value) {
                progressStatus++;
                handler.post(() -> circular_pro.setProgress(progressStatus));
                try {
                    Thread.sleep(10);
                } catch (Exception ignored) {}
            }
        }).start();
    }

    // ==============================
    // FAB MENU
    // ==============================

    private void initFAB() {
        add_btn = findViewById(R.id.add_btn);
        glucose_btn = findViewById(R.id.glucose_btn);
        medical_record_btn = findViewById(R.id.add_medical_records);
        blood_pressure_btn = findViewById(R.id.blood_pressure);

        add_btn.setOnClickListener(this);
        glucose_btn.setOnClickListener(this);
        medical_record_btn.setOnClickListener(this);
        blood_pressure_btn.setOnClickListener(this);
    }

    private void open_menu() {
        isMenu_open = true;
        add_btn.animate().rotation(45f).setDuration(300);
        glucose_btn.animate().translationY(0).alpha(1f).setDuration(300);
        medical_record_btn.animate().translationY(0).alpha(1f).setDuration(300);
        blood_pressure_btn.animate().translationY(0).alpha(1f).setDuration(300);
    }

    private void close_menu() {
        isMenu_open = false;
        add_btn.animate().rotation(0f).setDuration(300);
        glucose_btn.animate().translationY(traslationY).alpha(0f).setDuration(300);
        medical_record_btn.animate().translationY(traslationY).alpha(0f).setDuration(300);
        blood_pressure_btn.animate().translationY(traslationY).alpha(0f).setDuration(300);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.add_btn) {
            if (isMenu_open) close_menu();
            else open_menu();

        } else if (id == R.id.blood_pressure) {
            new ExampleDialog().show(getSupportFragmentManager(), "dialog");

        } else if (id == R.id.glucose_btn) {
            new HeightDialog().show(getSupportFragmentManager(), "dialog");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data every time user comes back
        GoogleSignInAccount account = GoogleSignIn.getAccountForExtension(this, fitnessOptions);
        if (GoogleSignIn.hasPermissions(account, fitnessOptions)) {
            readAllFitnessData();
        }
    }
}
