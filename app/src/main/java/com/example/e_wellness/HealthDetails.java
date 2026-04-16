package com.example.e_wellness;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class HealthDetails extends AppCompatActivity {

    public static TextView dateText;
    private static String Age;

    EditText hdweight, hdheight;
    Spinner gender;
    Button hdnextbtn;

    String gender_item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_details);

        hdweight = findViewById(R.id.Weight);
        hdheight = findViewById(R.id.Height);
        gender = findViewById(R.id.gender);
        hdnextbtn = findViewById(R.id.NextHomeBtn);
        dateText = findViewById(R.id.date);

        // Spinner setup
        List<String> categories = new ArrayList<>();
        categories.add("Choose Gender");
        categories.add("Male");
        categories.add("Female");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        gender.setAdapter(adapter);

        gender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                gender_item = parent.getItemAtPosition(pos).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        hdnextbtn.setOnClickListener(v -> {

            String height = hdheight.getText().toString().trim();
            String weight = hdweight.getText().toString().trim();
            String dob = dateText.getText().toString().trim();

            if (height.isEmpty() || weight.isEmpty() || dob.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Calculate BMI
            float h = Float.parseFloat(height) / 100;
            float w = Float.parseFloat(weight);
            float bmi = w / (h * h);

            // ✅ SAVE LOCALLY
            SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();

            editor.putString("height", height);
            editor.putString("weight", weight);
            editor.putString("gender", gender_item);
            editor.putString("dob", dob);
            editor.putString("bmi", String.valueOf(bmi));
            editor.putString("age", Age);

            // default health values
            editor.putString("steps", "0");
            editor.putString("calories", "0");
            editor.putString("heartrate", "0");

            editor.apply();

            Toast.makeText(this, "Saved Successfully", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this, HomePage.class));
            finish();
        });
    }

    public void btn_PickerDate(View view) {
        DialogFragment fragment = new DateFragment();
        fragment.show(getSupportFragmentManager(), "date picker");
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void populateSetDateText(int year, int month, int day) {
        dateText.setText(day + "/" + month + "/" + year);

        LocalDate today = LocalDate.now();
        LocalDate birthday = LocalDate.of(year, month, day);

        Period p = Period.between(birthday, today);
        Age = String.valueOf(p.getYears());
    }


}
