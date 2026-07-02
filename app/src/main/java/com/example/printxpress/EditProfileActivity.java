package com.example.printxpress;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    private EditText edtName, edtPhone, edtEmail;
    private ImageView imgEditProfile;
    private DatabaseHelper dbHelper;
    private int userId = -1;
    private Uri selectedImageUri = null;

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imgEditProfile.setImageURI(uri);
                    
                    // Persist permission for the URI
                    try {
                        getContentResolver().takePersistableUriPermission(uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        dbHelper = DatabaseHelper.getInstance(this);
        edtName = findViewById(R.id.edtEditName);
        edtPhone = findViewById(R.id.edtEditPhone);
        edtEmail = findViewById(R.id.edtEditEmail);
        imgEditProfile = findViewById(R.id.imgEditProfile);
        Button btnUpdate = findViewById(R.id.btnUpdateProfile);
        ImageButton btnBack = findViewById(R.id.btnBack);
        
        findViewById(R.id.btnChangePhoto).setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        imgEditProfile.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        btnBack.setOnClickListener(v -> finish());

        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);

        loadUserData();

        btnUpdate.setOnClickListener(v -> updateProfile());
    }

    private void loadUserData() {
        if (userId != -1) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS + " WHERE user_id = ?", new String[]{String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                int nameIdx = cursor.getColumnIndex("name");
                int phoneIdx = cursor.getColumnIndex("phone_number");
                int emailIdx = cursor.getColumnIndex("email");
                int imgIdx = cursor.getColumnIndex("profile_image");

                if (nameIdx != -1) edtName.setText(cursor.getString(nameIdx));
                if (phoneIdx != -1) edtPhone.setText(cursor.getString(phoneIdx));
                if (emailIdx != -1) edtEmail.setText(cursor.getString(emailIdx));
                
                if (imgIdx != -1) {
                    String imgUriStr = cursor.getString(imgIdx);
                    if (imgUriStr != null && !imgUriStr.isEmpty()) {
                        selectedImageUri = Uri.parse(imgUriStr);
                        imgEditProfile.setImageURI(selectedImageUri);
                    }
                }
            }
            cursor.close();
        }
    }

    private void updateProfile() {
        String name = edtName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone_number", phone);
        values.put("email", email);
        if (selectedImageUri != null) {
            values.put("profile_image", selectedImageUri.toString());
        }

        // Explicitly using "user_id" as the primary key column
        int result = db.update(DatabaseHelper.TABLE_USERS, values, "user_id = ?", new String[]{String.valueOf(userId)});

        if (result > 0) {
            // Update stored values in SharedPreferences for consistency
            SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("userName", name);
            if (selectedImageUri != null) {
                editor.putString("userImage", selectedImageUri.toString());
            }
            editor.apply();

            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed: User record not found", Toast.LENGTH_SHORT).show();
        }
    }
}
