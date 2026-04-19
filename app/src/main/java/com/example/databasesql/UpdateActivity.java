package com.example.databasesql;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UpdateActivity extends AppCompatActivity {

    private EditText editTextNom, editTextEmail, editTextPhone;
    private Button buttonUpdate, buttonCancel;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        editTextNom = findViewById(R.id.editTextNomUpdate);
        editTextEmail = findViewById(R.id.editTextEmailUpdate);
        editTextPhone = findViewById(R.id.editTextPhoneUpdate);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonCancel = findViewById(R.id.buttonCancel);

        // Get data from Intent
        userId = getIntent().getIntExtra("userId", -1);
        String name = getIntent().getStringExtra("userName");
        String email = getIntent().getStringExtra("userEmail");
        String phone = getIntent().getStringExtra("userPhone");

        // Set data to EditTexts
        editTextNom.setText(name);
        editTextEmail.setText(email);
        editTextPhone.setText(phone);

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUser();
            }
        });

        buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void updateUser() {
        String newName = editTextNom.getText().toString().trim();
        String newEmail = editTextEmail.getText().toString().trim();
        String newPhone = editTextPhone.getText().toString().trim();

        if (newName.isEmpty() || newEmail.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SQLiteDatabase db = openOrCreateDatabase("mydb.db", MODE_PRIVATE, null);
            db.execSQL("UPDATE users SET name = ?, email = ?, phone = ? WHERE id = ?",
                    new Object[]{newName, newEmail, newPhone, userId});
            db.close();
            Toast.makeText(this, "Utilisateur mis à jour", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}