package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.e_wellness.ml.CHD;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.ByteBuffer;

public class PredictCHD extends AppCompatActivity {


    EditText cholesterol, glucose, blood_pressure;
    Button btnPredict;
    TextView display_chd_result;

    String Age, bmi, heartrate;

    Float cholesterol_res, sysBP, diaBP, glucose_res;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_predict_c_h_d);

        cholesterol = findViewById(R.id.cholesterol);
        glucose = findViewById(R.id.glucose);
        blood_pressure = findViewById(R.id.bp);
        btnPredict = findViewById(R.id.predict);
        display_chd_result = findViewById(R.id.display_chd_result);

        // ✅ Get data from intent
        Intent intent = getIntent();

        cholesterol_res = Float.parseFloat(intent.getStringExtra("Cholesterol"));
        sysBP = Float.parseFloat(intent.getStringExtra("sysBP"));
        glucose_res = Float.parseFloat(intent.getStringExtra("Glucose"));
        diaBP = Float.parseFloat(intent.getStringExtra("diaBP"));

        cholesterol.setText(String.valueOf(cholesterol_res));
        blood_pressure.setText(String.valueOf(sysBP));
        glucose.setText(String.valueOf(glucose_res));

        // ✅ Get user data locally
        SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);

        Age = sp.getString("age", "25");
        bmi = sp.getString("bmi", "22");
        heartrate = sp.getString("heartrate", "80");

        btnPredict.setOnClickListener(v -> {

            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(7 * 4);

            byteBuffer.putFloat(Float.parseFloat(Age));
            byteBuffer.putFloat(cholesterol_res);
            byteBuffer.putFloat(sysBP);
            byteBuffer.putFloat(diaBP);
            byteBuffer.putFloat(Float.parseFloat(bmi));
            byteBuffer.putFloat(Float.parseFloat(heartrate));
            byteBuffer.putFloat(glucose_res);

            try {
                CHD model = CHD.newInstance(this);

                TensorBuffer inputFeature0 =
                        TensorBuffer.createFixedSize(new int[]{1, 7}, DataType.FLOAT32);
                inputFeature0.loadBuffer(byteBuffer);

                CHD.Outputs outputs = model.process(inputFeature0);
                float[] result = outputs.getOutputFeature0AsTensorBuffer().getFloatArray();

                if (result[0] == 1.0) {
                    display_chd_result.setText("⚠️ CHD Risk Detected");

                    // save locally
                    sp.edit().putString("chd", "1").apply();

                } else {
                    display_chd_result.setText("✅ No CHD Risk");

                    sp.edit().putString("chd", "0").apply();
                }

                model.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }


}
