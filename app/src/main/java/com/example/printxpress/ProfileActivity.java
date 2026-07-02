package com.example.printxpress;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtName, txtEmail, txtPhone;
    private ImageView imgProfileDetail;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = DatabaseHelper.getInstance(this);
        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        imgProfileDetail = findViewById(R.id.imgProfileDetail);
        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnEditProfile = findViewById(R.id.btnEditProfile);

        btnBack.setOnClickListener(v -> finish());
        
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);

        if (userId != -1) {
            try (SQLiteDatabase db = dbHelper.getReadableDatabase();
                 Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS + " WHERE user_id = ?", new String[]{String.valueOf(userId)})) {

                if (cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex("name");
                    int emailIndex = cursor.getColumnIndex("email");
                    int phoneIndex = cursor.getColumnIndex("phone_number");
                    int imgIndex = cursor.getColumnIndex("profile_image");

                    if (nameIndex != -1) txtName.setText(cursor.getString(nameIndex));
                    if (emailIndex != -1) txtEmail.setText(cursor.getString(emailIndex));
                    if (phoneIndex != -1) txtPhone.setText(cursor.getString(phoneIndex));

                    if (imgIndex != -1) {
                        String imgUri = cursor.getString(imgIndex);
                        if (imgUri != null && !imgUri.isEmpty()) {
                            imgProfileDetail.setImageURI(Uri.parse(imgUri));
                        }
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("ProfileActivity", "Error loading profile", e);
            }
        }
    }
}
