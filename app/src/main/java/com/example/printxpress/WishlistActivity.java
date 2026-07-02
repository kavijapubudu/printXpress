package com.example.printxpress;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class WishlistActivity extends AppCompatActivity {

    private RecyclerView rvWishlist;
    private WishlistAdapter adapter;
    private final List<WishlistAdapter.WishlistItem> wishlistItems = new ArrayList<>();
    private TextView txtEmpty;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        dbHelper = DatabaseHelper.getInstance(this);
        rvWishlist = findViewById(R.id.rvWishlist);
        txtEmpty = findViewById(R.id.txtEmptyWishlist);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvWishlist.setLayoutManager(new LinearLayoutManager(this));
        loadWishlist();
    }

    private void loadWishlist() {
        wishlistItems.clear();
        SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        if (userId != -1) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_WISHLIST + " WHERE user_id = ?", new String[]{"" + userId})) {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
                    int image = cursor.getInt(cursor.getColumnIndexOrThrow("product_image"));
                    wishlistItems.add(new WishlistAdapter.WishlistItem(id, name, image));
                }
            }
        }

        if (wishlistItems.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            rvWishlist.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            rvWishlist.setVisibility(View.VISIBLE);
        }

        adapter = new WishlistAdapter(wishlistItems, new WishlistAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(WishlistAdapter.WishlistItem item) {
                Intent intent = new Intent(WishlistActivity.this, ProductDetailActivity.class);
                intent.putExtra("PRODUCT_NAME", item.getProductName());
                intent.putExtra("PRODUCT_IMAGE", item.getProductImage());
                startActivity(intent);
            }

            @Override
            public void onRemoveClick(int position) {
                removeItem(position);
            }
        });
        rvWishlist.setAdapter(adapter);
    }

    private void removeItem(int position) {
        WishlistAdapter.WishlistItem item = wishlistItems.get(position);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_WISHLIST, "id = ?", new String[]{"" + item.getId()});

        wishlistItems.remove(position);
        adapter.notifyItemRemoved(position);
        
        if (wishlistItems.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            rvWishlist.setVisibility(View.GONE);
        }
        
        Toast.makeText(this, R.string.remove_wishlist, Toast.LENGTH_SHORT).show();
    }
}
