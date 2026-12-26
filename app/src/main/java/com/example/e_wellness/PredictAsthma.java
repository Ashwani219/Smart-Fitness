package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

/** Displays fixed fictional data only; does not read, classify, or save measurements. */
public class PredictAsthma extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_predict_asthma);
    }
}
