package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Random;

public class SignUp extends AppCompatActivity {


    EditText sFirstName, sLastName, sPassword, sMobile, sEmail;
    Button sRegisterbtn;
    TextView bktlogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        sFirstName = findViewById(R.id.FirstName);
        sLastName = findViewById(R.id.LastName);
        sPassword = findViewById(R.id.Password);
        sMobile = findViewById(R.id.MobileNo);
        sEmail = findViewById(R.id.Email);
        sRegisterbtn = findViewById(R.id.Register);
        bktlogin = findViewById(R.id.backtologin);

        sRegisterbtn.setOnClickListener(v -> {

            String firstname = sFirstName.getText().toString().trim();
            String lastname = sLastName.getText().toString().trim();
            String email = sEmail.getText().toString().trim();
            String password = sPassword.getText().toString().trim();
            String mobile = sMobile.getText().toString().trim();
            String username = generateUsername();

            // ✅ Validation
            if (TextUtils.isEmpty(firstname)) {
                sFirstName.setError("First Name Required");
                return;
            }
            if (TextUtils.isEmpty(lastname)) {
                sLastName.setError("Last Name Required");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                sEmail.setError("Email Required");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                sPassword.setError("Password Required");
                return;
            }
            if (password.length() < 6) {
                sPassword.setError("Min 6 characters required");
                return;
            }
            if (TextUtils.isEmpty(mobile)) {
                sMobile.setError("Mobile Required");
                return;
            }

            // ✅ SAVE LOCALLY
            SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();

            editor.putString("firstname", firstname);
            editor.putString("lastname", lastname);
            editor.putString("email", email);
            editor.putString("password", password);
            editor.putString("mobile", mobile);
            editor.putString("username", username);

            editor.apply();

            Toast.makeText(this, "Signup Successful", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(SignUp.this, MainActivity.class));
            finish();
        });

        bktlogin.setOnClickListener(v -> {
            startActivity(new Intent(SignUp.this, MainActivity.class));
        });
    }

    // ✅ Generate random username
    private String generateUsername() {
        Random random = new Random();
        return "user" + (1000 + random.nextInt(9000));
    }


}
