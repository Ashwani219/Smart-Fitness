package com.example.e_wellness;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDialogFragment;

import static android.content.Context.MODE_PRIVATE;

public class ExampleDialog extends AppCompatDialogFragment {


    private EditText editTextUsername;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        LayoutInflater inflater = getActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.popup_window, null);

        editTextUsername = view.findViewById(R.id.weight);

        builder.setView(view)
                .setTitle("Update Weight")
                .setNegativeButton("Cancel", (dialog, which) -> {

                })
                .setPositiveButton("OK", (dialog, which) -> {

                    String weight = editTextUsername.getText().toString().trim();

                    if (weight.isEmpty()) {
                        Toast.makeText(getActivity(), "Enter weight", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // ✅ SAVE LOCALLY
                    SharedPreferences sp = getActivity().getSharedPreferences("user_data", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sp.edit();

                    editor.putString("weight", weight);
                    editor.apply();

                    Toast.makeText(getActivity(), "Weight Updated", Toast.LENGTH_SHORT).show();
                });

        return builder.create();
    }


}
