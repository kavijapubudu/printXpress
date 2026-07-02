package com.example.printxpress;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtName, edtPhone, edtEmail, edtPassword;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = DatabaseHelper.getInstance(this);
        edtName = findViewById(R.id.edtRegName);
        edtPhone = findViewById(R.id.edtRegPhone);
        edtEmail = findViewById(R.id.edtRegEmail);
        edtPassword = findViewById(R.id.edtRegPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        android.widget.TextView btnLogin = findViewById(R.id.btnSignWithPass);
        android.widget.ImageButton btnGoogle = findViewById(R.id.btnGoogleReg);
        android.widget.ImageButton btnFacebook = findViewById(R.id.btnFacebookReg);

        btnRegister.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
                Toast.makeText(RegisterActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                if (registerUser(name, phone, email, pass)) {
                    Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnLogin.setOnClickListener(v -> finish());

        btnGoogle.setOnClickListener(v -> Toast.makeText(this, "Connecting to Google...", Toast.LENGTH_SHORT).show());
        btnFacebook.setOnClickListener(v -> Toast.makeText(this, "Connecting to Facebook...", Toast.LENGTH_SHORT).show());
    }

    private boolean registerUser(String name, String phone, String email, String password) {
        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("phone_number", phone);
            values.put("email", email);
            values.put("password", password);
            long result = db.insert(DatabaseHelper.TABLE_USERS, null, values);
            return result != -1;
        } catch (Exception e) {
            android.util.Log.e("RegisterActivity", "Registration error", e);
            return false;
        }
    }
}
