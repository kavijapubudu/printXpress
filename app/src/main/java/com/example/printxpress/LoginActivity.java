package com.example.printxpress;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.CheckBox;
import android.widget.ImageView;

import java.util.Objects;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private CheckBox chkRemember;
    private DatabaseHelper dbHelper;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = DatabaseHelper.getInstance(this);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        chkRemember = findViewById(R.id.chkRemember);
        ImageView imgShowPassword = findViewById(R.id.imgShowPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView txtRegister = findViewById(R.id.txtRegister);
        ImageButton btnGoogle = findViewById(R.id.btnGoogle);
        ImageButton btnFacebook = findViewById(R.id.btnFacebook);

        // Load remembered email
        SharedPreferences sessionPrefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        if (sessionPrefs.getBoolean("rememberMe", false)) {
            edtEmail.setText(sessionPrefs.getString("rememberedEmail", ""));
            chkRemember.setChecked(true);
        }

        imgShowPassword.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible) {
                edtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                imgShowPassword.setAlpha(1.0f);
            } else {
                edtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                imgShowPassword.setAlpha(0.3f);
            }
            edtPassword.setSelection(edtPassword.getText().length());
        });

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
                Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                UserData user = authenticateUser(email, pass);
                if (user != null) {
                    // Save login state
                    SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("isLoggedIn", true);
                    editor.putInt("userId", user.userId);
                    editor.putString("userName", user.name);
                    editor.putString("userEmail", user.email);
                    
                    // Handle Remember Me
                    if (chkRemember.isChecked()) {
                        editor.putBoolean("rememberMe", true);
                        editor.putString("rememberedEmail", email);
                    } else {
                        editor.putBoolean("rememberMe", false);
                        editor.putString("rememberedEmail", "");
                    }

                    editor.apply();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                }
            }
        });

        txtRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnGoogle.setOnClickListener(v -> {
            Toast.makeText(this, "Connecting to Google...", Toast.LENGTH_SHORT).show();
            handleSocialLogin("Google User", "google_user@gmail.com");
        });

        btnFacebook.setOnClickListener(v -> {
            Toast.makeText(this, "Connecting to Facebook...", Toast.LENGTH_SHORT).show();
            handleSocialLogin("Facebook User", "fb_user@facebook.com");
        });
    }

    private void handleSocialLogin(String name, String email) {
        // Mock social login success
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putInt("userId", 0); // 0 for social login mock
        editor.putString("userName", name);
        editor.putString("userEmail", email);
        editor.apply();

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private UserData authenticateUser(String email, String password) {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT user_id, name, email, password FROM " + DatabaseHelper.TABLE_USERS +
                     " WHERE email=?", new String[]{email})) {

            if (cursor.moveToFirst()) {
                String dbPassword = cursor.getString(3);
                if (Objects.equals(dbPassword, password)) {
                    return new UserData(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getString(2)
                    );
                } else {
                    Toast.makeText(LoginActivity.this, "Incorrect password. Please try again.", Toast.LENGTH_SHORT).show();
                    return null;
                }
            } else {
                Toast.makeText(LoginActivity.this, "User not found. Please register first.", Toast.LENGTH_SHORT).show();
                return null;
            }
        } catch (Exception e) {
            android.util.Log.e("LoginActivity", "Authentication error", e);
            Toast.makeText(this, "Database error occurred", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private static class UserData {
        int userId;
        String name;
        String email;

        UserData(int userId, String name, String email) {
            this.userId = userId;
            this.name = name;
            this.email = email;
        }
    }
}
