package com.example.e_wellness;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.ibm.cloud.sdk.core.http.Response;
import com.ibm.cloud.sdk.core.http.ServiceCall;
import com.ibm.cloud.sdk.core.security.IamAuthenticator;
import com.ibm.watson.assistant.v2.Assistant;
import com.ibm.watson.assistant.v2.model.*;

import java.util.ArrayList;
import java.util.List;

public class Chatbot extends AppCompatActivity {


    private static String TAG = "Chatbot";

    private RecyclerView recyclerView;
    private ChatAdapter mAdapter;
    private ArrayList messageArrayList;
    private EditText inputMessage;
    private ImageButton btnSend;

    private boolean initialRequest;
    private Context mContext;

    private Assistant watsonAssistant;
    private Response<SessionResponse> watsonAssistantSession;

    // ✅ Local user data
    String Username = "User";

    private void createServices() {
        watsonAssistant = new Assistant("2019-02-28",
                new IamAuthenticator(getString(R.string.assistant_apikey)));
        watsonAssistant.setServiceUrl(getString(R.string.assistant_url));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        mContext = getApplicationContext();

        // ✅ Get user locally
        SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);
        Username = sp.getString("username", "User");

        inputMessage = findViewById(R.id.message);
        btnSend = findViewById(R.id.btn_send);
        recyclerView = findViewById(R.id.recycler_view);

        messageArrayList = new ArrayList<>();
        mAdapter = new ChatAdapter(messageArrayList);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(mAdapter);

        initialRequest = true;

        btnSend.setOnClickListener(v -> {
            if (checkInternetConnection()) {
                sendMessage();
            }
        });

        createServices();
        sendMessage();

        // 🔽 Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setSelectedItemId(R.id.chatbot);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.chatbot) {
                return true;

            } else if (id == R.id.homepage) {
                startActivity(new Intent(this, HomePage.class));
                return true;

            } else if (id == R.id.profile) {
                startActivity(new Intent(this, Profile.class));
                return true;
            }
            return false;
        });
    }

    private void sendMessage() {

        final String inputmessage = inputMessage.getText().toString().trim();

        Message inputMsg = new Message();
        inputMsg.setMessage(inputmessage);
        inputMsg.setId("1");
        messageArrayList.add(inputMsg);

        inputMessage.setText("");
        mAdapter.notifyDataSetChanged();

        new Thread(() -> {
            try {
                if (watsonAssistantSession == null) {
                    ServiceCall<SessionResponse> call =
                            watsonAssistant.createSession(
                                    new CreateSessionOptions.Builder()
                                            .assistantId(getString(R.string.assistant_id))
                                            .build());

                    watsonAssistantSession = call.execute();
                }

                MessageInput input = new MessageInput.Builder()
                        .text(inputmessage)
                        .build();

                MessageOptions options = new MessageOptions.Builder()
                        .assistantId(getString(R.string.assistant_id))
                        .input(input)
                        .sessionId(watsonAssistantSession.getResult().getSessionId())
                        .build();

                Response<MessageResponse> response = watsonAssistant.message(options).execute();

                if (response != null &&
                        response.getResult().getOutput() != null) {

                    List<RuntimeResponseGeneric> responses =
                            response.getResult().getOutput().getGeneric();

                    for (RuntimeResponseGeneric r : responses) {

                        Message outMessage = new Message();
                        outMessage.setMessage(r.text());
                        outMessage.setId("2");

                        messageArrayList.add(outMessage);
                    }

                    runOnUiThread(() -> {
                        mAdapter.notifyDataSetChanged();
                        recyclerView.smoothScrollToPosition(mAdapter.getItemCount() - 1);
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private boolean checkInternetConnection() {
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

        if (activeNetwork != null && activeNetwork.isConnected()) {
            return true;
        } else {
            Toast.makeText(this, "No Internet", Toast.LENGTH_SHORT).show();
            return false;
        }
    }


}
