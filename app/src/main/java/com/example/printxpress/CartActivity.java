package com.example.printxpress;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private CartAdapter adapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private TextView txtSubtotal;
    private DatabaseHelper dbHelper;
    private double totalAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = DatabaseHelper.getInstance(this);
        rvCart = findViewById(R.id.rvCartItems);
        txtSubtotal = findViewById(R.id.txtCartSubtotal);
        Button btnCheckout = findViewById(R.id.btnCartCheckout);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvCart.setLayoutManager(new LinearLayoutManager(this));
        loadCartItems();

        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            // Passing the first item's details for simplicity in the current CheckoutActivity
            // In a real app, you'd handle multiple items.
            Intent intent = new Intent(this, CheckoutActivity.class);
            intent.putExtra("PRODUCT_NAME", "Cart Order (" + cartItems.size() + " items)");
            intent.putExtra("TOTAL_PRICE", totalAmount);
            startActivity(intent);
        });
    }

    private void loadCartItems() {
        cartItems.clear();
        totalAmount = 0;
        SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        if (userId != -1) {
            try (SQLiteDatabase db = dbHelper.getReadableDatabase();
                 Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_CART + " WHERE user_id = ?", new String[]{String.valueOf(userId)})) {
                
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
                    double price = cursor.getDouble(cursor.getColumnIndexOrThrow("total_price"));
                    String options = cursor.getString(cursor.getColumnIndexOrThrow("options"));
                    String artwork = cursor.getString(cursor.getColumnIndexOrThrow("artwork_uri"));

                    cartItems.add(new CartItem(id, name, price, options, artwork));
                    totalAmount += price;
                }
            } catch (Exception e) {
                android.util.Log.e("CartActivity", "Error loading cart items", e);
            }
        }

        adapter = new CartAdapter(cartItems, this::removeItem);
        rvCart.setAdapter(adapter);
        txtSubtotal.setText(String.format(Locale.getDefault(), "LKR %.2f", totalAmount));
    }

    private void removeItem(int position) {
        CartItem item = cartItems.get(position);
        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            db.delete(DatabaseHelper.TABLE_CART, "id = ?", new String[]{String.valueOf(item.getId())});
            
            cartItems.remove(position);
            adapter.notifyItemRemoved(position);
            totalAmount -= item.getTotalPrice();
            txtSubtotal.setText(String.format(Locale.getDefault(), "LKR %.2f", totalAmount));
            Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            android.util.Log.e("CartActivity", "Error removing item", e);
        }
    }
}
