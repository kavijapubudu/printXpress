package com.example.printxpress;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddressActivity extends AppCompatActivity {

    private EditText edtAddressLine, edtCity;
    private DatabaseHelper dbHelper;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address);

        dbHelper = DatabaseHelper.getInstance(this);
        edtAddressLine = findViewById(R.id.edtAddressLine);
        edtCity = findViewById(R.id.edtCity);
        Button btnSaveAddress = findViewById(R.id.btnSaveAddress);
        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);

        loadAddress();

        btnSaveAddress.setOnClickListener(v -> saveAddress());
    }

    private void loadAddress() {
        if (userId != -1) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_ADDRESSES + " WHERE user_id = ?", new String[]{String.valueOf(userId)});
            if (cursor.moveToFirst()) {
                int addressIndex = cursor.getColumnIndex("address_line");
                int cityIndex = cursor.getColumnIndex("city");
                if (addressIndex != -1) edtAddressLine.setText(cursor.getString(addressIndex));
                if (cityIndex != -1) edtCity.setText(cursor.getString(cityIndex));
            }
            cursor.close();
        }
    }

    private void saveAddress() {
        String address = edtAddressLine.getText().toString().trim();
        String city = edtCity.getText().toString().trim();

        if (address.isEmpty() || city.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("address_line", address);
        values.put("city", city);

        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_ADDRESSES + " WHERE user_id = ?", new String[]{String.valueOf(userId)});
        if (cursor.getCount() > 0) {
            db.update(DatabaseHelper.TABLE_ADDRESSES, values, "user_id = ?", new String[]{String.valueOf(userId)});
        } else {
            db.insert(DatabaseHelper.TABLE_ADDRESSES, null, values);
        }
        cursor.close();

        Toast.makeText(this, "Address updated successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}
