package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.e_wellness.ml.Diabetes;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.ByteBuffer;

public class PredictDiabetes extends AppCompatActivity {


    EditText glucose, blood_pressure;
    Button btnPredict;
    TextView display_diabetes_result;

    Float pregnancies, glucose_res, BP_res, skin_thickness, insulin, BMI, DPF, age;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_predict_diabetes);

        glucose = findViewById(R.id.glucose);
        blood_pressure = findViewById(R.id.bp);
        btnPredict = findViewById(R.id.predict);
        display_diabetes_result = findViewById(R.id.display_diabetes_result);

        // ✅ Get data from intent
        Intent intent = getIntent();

        pregnancies = Float.parseFloat(intent.getStringExtra("Pregnancies"));
        glucose_res = Float.parseFloat(intent.getStringExtra("Glucose"));
        BP_res = Float.parseFloat(intent.getStringExtra("Blood Pressure"));
        skin_thickness = Float.parseFloat(intent.getStringExtra("Skin Thickness"));
        insulin = Float.parseFloat(intent.getStringExtra("Insulin"));
        BMI = Float.parseFloat(intent.getStringExtra("BMI"));
        DPF = Float.parseFloat(intent.getStringExtra("DPF"));
        age = Float.parseFloat(intent.getStringExtra("Age"));

        glucose.setText(String.valueOf(glucose_res));
        blood_pressure.setText(String.valueOf(BP_res));

        // ✅ Get local updated values (optional override)
        SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);
        BMI = Float.parseFloat(sp.getString("bmi", String.valueOf(BMI)));
        age = Float.parseFloat(sp.getString("age", String.valueOf(age)));

        btnPredict.setOnClickListener(v -> {

            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(8 * 4);

            byteBuffer.putFloat(pregnancies);
            byteBuffer.putFloat(glucose_res);
            byteBuffer.putFloat(BP_res);
            byteBuffer.putFloat(skin_thickness);
            byteBuffer.putFloat(insulin);
            byteBuffer.putFloat(BMI);
            byteBuffer.putFloat(DPF);
            byteBuffer.putFloat(age);

            try {
                Diabetes model = Diabetes.newInstance(this);

                TensorBuffer inputFeature0 =
                        TensorBuffer.createFixedSize(new int[]{1, 8}, DataType.FLOAT32);
                inputFeature0.loadBuffer(byteBuffer);

                float[] result = model.process(inputFeature0)
                        .getOutputFeature0AsTensorBuffer()
                        .getFloatArray();

                if (result[0] == 1.0) {
                    display_diabetes_result.setText("⚠️ Diabetic Risk Detected");

                    sp.edit().putString("diabetes", "1").apply();

                } else {
                    display_diabetes_result.setText("✅ No Diabetes Risk");

                    sp.edit().putString("diabetes", "0").apply();
                }

                model.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }


}
