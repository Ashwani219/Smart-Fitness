package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class PredictAsthma extends AppCompatActivity {


    EditText SpO2, heartrate, respiration;
    Float oxygen, heart_rate, respiration_val;
    TextView asthma_result;
    Button predict_asthma;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_predict_asthma);

        SpO2 = findViewById(R.id.oxygen);
        heartrate = findViewById(R.id.heartrate);
        respiration = findViewById(R.id.respiration);
        asthma_result = findViewById(R.id.display_asthma_result);
        predict_asthma = findViewById(R.id.predict);

        // ✅ Get data from previous screen
        Intent intent = getIntent();

        oxygen = Float.valueOf(intent.getStringExtra("SpO2"));
        heart_rate = Float.valueOf(intent.getStringExtra("Heart_Rate"));
        respiration_val = Float.valueOf(intent.getStringExtra("Respiratory_Rate"));

        SpO2.setText(String.valueOf(oxygen));
        heartrate.setText(String.valueOf(heart_rate));
        respiration.setText(String.valueOf(respiration_val));

        // ✅ Save locally (optional)
        SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);
        sp.edit().putString("respiration", String.valueOf(respiration_val)).apply();

        predict_asthma.setOnClickListener(v -> {

            if (oxygen < 95 && heart_rate > 100 && respiration_val > 20) {

                asthma_result.setText("⚠️ You might have Asthma");

                // Save result locally
                sp.edit().putString("asthma", "1").apply();

                Toast.makeText(this, "High Risk Detected", Toast.LENGTH_SHORT).show();

            } else {

                asthma_result.setText("✅ You don't have Asthma");

                sp.edit().putString("asthma", "0").apply();
            }
        });
    }


}
