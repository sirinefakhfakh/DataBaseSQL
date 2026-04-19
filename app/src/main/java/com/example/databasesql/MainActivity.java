package com.example.databasesql;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNom, editTextEmail, editTextPhone;
    private RadioGroup radioGroupRole;
    private Button buttonAjouter, buttonVoirBase;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextNom = findViewById(R.id.editTextNom);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPhone = findViewById(R.id.editTextPhone);
        radioGroupRole = findViewById(R.id.radioGroupRole);
        buttonAjouter = findViewById(R.id.button3); // "Ajouter"
        buttonVoirBase = findViewById(R.id.button2); // "Voir Base"

        db = openOrCreateDatabase("mydb.db", MODE_PRIVATE, null);

        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT, phone TEXT)");
            db.execSQL("ALTER TABLE users ADD COLUMN role TEXT");
        } catch (Exception e) {
        }

        buttonAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editTextNom.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();
                String phone = editTextPhone.getText().toString().trim();
                
                int selectedId = radioGroupRole.getCheckedRadioButtonId();
                if (selectedId == -1) {
                    Toast.makeText(MainActivity.this, "Veuillez sélectionner un rôle", Toast.LENGTH_SHORT).show();
                    return;
                }
                RadioButton selectedRoleBtn = findViewById(selectedId);
                String role = selectedRoleBtn.getText().toString();

                if (name.isEmpty()) {
                    editTextNom.setError("Champ obligatoire");
                    return;
                }
                if (email.isEmpty()) {
                    editTextEmail.setError("Champ obligatoire");
                    return;
                }
                if (phone.isEmpty()) {
                    editTextPhone.setError("Champ obligatoire");
                    return;
                }

                // Email validation
                boolean isAcceptedProvider = email.endsWith("@gmail.com") || 
                                           email.endsWith("@outlook.com") || 
                                           email.endsWith("@yahoo.com");
                                           
                if (!isAcceptedProvider || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    editTextEmail.setError("L'email doit être au format valide (@gmail.com, @outlook.com, ou @yahoo.com)");
                    return;
                }

                // Phone validation
                if (phone.length() != 8 || !phone.matches("\\d+")) {
                    editTextPhone.setError("Le numéro doit contenir exactement 8 chiffres");
                    return;
                }

                try {
                    db.execSQL("INSERT INTO users (name, email, phone, role) VALUES (?, ?, ?, ?)", new Object[]{name, email, phone, role});
                    Toast.makeText(MainActivity.this, "Utilisateur ajouté avec succès", Toast.LENGTH_SHORT).show();
                    editTextNom.setText("");
                    editTextEmail.setText("");
                    editTextPhone.setText("");
                    radioGroupRole.clearCheck();

                    editTextNom.setError(null);
                    editTextEmail.setError(null);
                    editTextPhone.setError(null);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Erreur lors de l'ajout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }
        });

        buttonVoirBase.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ManagingDB.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }
        super.onDestroy();
    }
}