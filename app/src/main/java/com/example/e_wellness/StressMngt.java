package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import android.view.View;

public class StressMngt extends AppCompatActivity {


    private RadioGroup radioGroup1, radioGroup2, radioGroup3, radioGroup4, radioGroup5;
    Button btnPredict;
    TextView display_stress_level;

    int diabetes = 0, chd = 0, asthma = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stress_mngt);

        btnPredict = findViewById(R.id.btnPredict);

        radioGroup1 = findViewById(R.id.radioGroup1);
        radioGroup2 = findViewById(R.id.radioGroup2);
        radioGroup3 = findViewById(R.id.radioGroup3);
        radioGroup4 = findViewById(R.id.radioGroup4);
        radioGroup5 = findViewById(R.id.radioGroup5);

        display_stress_level = findViewById(R.id.display_stress_level);

        // ✅ Get saved health data
        SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);

        diabetes = Integer.parseInt(sp.getString("diabetes", "0"));
        chd = Integer.parseInt(sp.getString("chd", "0"));
        asthma = Integer.parseInt(sp.getString("asthma", "0"));

        btnPredict.setOnClickListener(v -> {

            int Score = 0;

            int id1 = radioGroup1.getCheckedRadioButtonId();
            int id2 = radioGroup2.getCheckedRadioButtonId();
            int id3 = radioGroup3.getCheckedRadioButtonId();
            int id4 = radioGroup4.getCheckedRadioButtonId();
            int id5 = radioGroup5.getCheckedRadioButtonId();

            if (id1 == -1 || id2 == -1 || id3 == -1 || id4 == -1 || id5 == -1) {
                Toast.makeText(this, "Please answer all questions", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton r1 = findViewById(id1);
            RadioButton r2 = findViewById(id2);
            RadioButton r3 = findViewById(id3);
            RadioButton r4 = findViewById(id4);
            RadioButton r5 = findViewById(id5);

            if (r1.getText().toString().trim().equalsIgnoreCase("Yes")) Score += 2;
            if (r2.getText().toString().trim().equalsIgnoreCase("Yes")) Score += 2;
            if (r3.getText().toString().trim().equalsIgnoreCase("Yes")) Score += 2;
            if (r4.getText().toString().trim().equalsIgnoreCase("Yes")) Score += 2;
            if (r5.getText().toString().trim().equalsIgnoreCase("Yes")) Score += 2;

            // Add disease risk
            if (diabetes == 1) Score += 5;
            if (asthma == 1) Score += 5;
            if (chd == 1) Score += 5;

            // Result
            if (Score <= 6) {
                display_stress_level.setText("🟢 Low Stress");
            } else if (Score <= 15) {
                display_stress_level.setText("🟡 Moderate Stress");
            } else {
                display_stress_level.setText("🔴 High Stress");
            }

            // ✅ Save locally
            sp.edit().putString("stress_score", String.valueOf(Score)).apply();
        });
    }


}
