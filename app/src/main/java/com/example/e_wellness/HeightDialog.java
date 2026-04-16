package com.example.e_wellness;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDialogFragment;

import static android.content.Context.MODE_PRIVATE;

public class HeightDialog extends AppCompatDialogFragment {


    private EditText editTextUsername;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        LayoutInflater inflater = getActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.height_popup_window, null);

        editTextUsername = view.findViewById(R.id.height);

        builder.setView(view)
                .setTitle("Update Height")
                .setNegativeButton("Cancel", (dialog, which) -> {
                })
                .setPositiveButton("OK", (dialog, which) -> {

                    String height = editTextUsername.getText().toString().trim();

                    if (height.isEmpty()) {
                        Toast.makeText(getActivity(), "Enter height", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // ✅ SAVE LOCALLY
                    SharedPreferences sp = getActivity().getSharedPreferences("user_data", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sp.edit();

                    editor.putString("height", height);
                    editor.apply();

                    Toast.makeText(getActivity(), "Height Updated", Toast.LENGTH_SHORT).show();
                });

        return builder.create();
    }


}
