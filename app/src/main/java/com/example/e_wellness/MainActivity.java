package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {


    EditText mEmail, mPassword;
    Button mLoginBtn;
    TextView signUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mEmail = findViewById(R.id.Email);
        mPassword = findViewById(R.id.Password);
        mLoginBtn = findViewById(R.id.LoginBtn);
        signUp = findViewById(R.id.SignupBtn);

        signUp();

        mLoginBtn.setOnClickListener(v -> {

            String email = mEmail.getText().toString().trim();
            String password = mPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                mEmail.setError("Email Required");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                mPassword.setError("Password Required");
                return;
            }
            if (password.length() < 6) {
                mPassword.setError("Min 6 characters required");
                return;
            }

            // ✅ GET SAVED DATA
            SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);

            String savedEmail = sp.getString("email", "");
            String savedPassword = sp.getString("password", "");

            // ✅ CHECK LOGIN
            if (email.equals(savedEmail) && password.equals(savedPassword)) {
                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

                startActivity(new Intent(MainActivity.this, HomePage.class));
                finish();

            } else {
                Toast.makeText(this, "Invalid Email or Password", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void signUp() {
        signUp.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SignUp.class));
        });
    }


}
