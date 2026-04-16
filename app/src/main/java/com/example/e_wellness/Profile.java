package com.example.e_wellness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Profile extends AppCompatActivity {


    TextView prousername, profirstname, prolastname, pflname, proheight, proweight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prousername = findViewById(R.id.PUserName);
        profirstname = findViewById(R.id.PFirstName);
        prolastname = findViewById(R.id.PLastName);
        pflname = findViewById(R.id.PFLName);
        proheight = findViewById(R.id.Height);
        proweight = findViewById(R.id.Weight);

        // ✅ LOAD DATA FROM LOCAL STORAGE
        SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);

        String username = sp.getString("username", "user");
        String firstname = sp.getString("firstname", "First");
        String lastname = sp.getString("lastname", "Last");

        prousername.setText(username);
        profirstname.setText(firstname);
        prolastname.setText(lastname);

        // initials
        String initials = firstname.substring(0, 1).toUpperCase() +
                lastname.substring(0, 1).toUpperCase();
        pflname.setText(initials);

        // optional (if saved)
        proheight.setText(sp.getString("height", "0") + " cm");
        proweight.setText(sp.getString("weight", "0") + " kg");


        // 🔽 Bottom Navigation (already correct)
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setSelectedItemId(R.id.profile);

        bottomNavigationView.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.homepage) {
                startActivity(new Intent(getApplicationContext(), HomePage.class));
                overridePendingTransition(0, 0);
                return true;

            } else if (id == R.id.chatbot) {
                startActivity(new Intent(getApplicationContext(), Chatbot.class));
                overridePendingTransition(0, 0);
                return true;

            } else if (id == R.id.profile) {
                return true;
            }

            return false;
        });
    }


}
