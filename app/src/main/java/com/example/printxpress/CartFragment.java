package com.example.printxpress;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {

    private RecyclerView rvCart;
    private CartAdapter adapter;
    private final List<CartItem> cartItems = new ArrayList<>();
    private TextView txtSubtotal;
    private DatabaseHelper dbHelper;
    private double totalAmount = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(getContext());
        rvCart = view.findViewById(R.id.rvCartItems);
        txtSubtotal = view.findViewById(R.id.txtCartSubtotal);
        Button btnCheckout = view.findViewById(R.id.btnCartCheckout);

        rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        loadCartItems();

        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(getActivity(), CheckoutActivity.class);
            intent.putExtra("PRODUCT_NAME", "Cart Order (" + cartItems.size() + " items)");
            intent.putExtra("TOTAL_PRICE", totalAmount);
            startActivity(intent);
        });
    }

    private void loadCartItems() {
        cartItems.clear();
        totalAmount = 0;
        if (getContext() == null) return;
        
        SharedPreferences prefs = getContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        if (userId != -1) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.rawQuery("SELECT id, product_name, total_price, options, artwork_uri FROM " + DatabaseHelper.TABLE_CART + " WHERE user_id = ?", new String[]{"" + userId})) {
                
                int idCol = cursor.getColumnIndex("id");
                int nameCol = cursor.getColumnIndex("product_name");
                int priceCol = cursor.getColumnIndex("total_price");
                int optionsCol = cursor.getColumnIndex("options");
                int artworkCol = cursor.getColumnIndex("artwork_uri");

                while (cursor.moveToNext()) {
                    int id = cursor.getInt(idCol);
                    String name = cursor.getString(nameCol);
                    double price = cursor.getDouble(priceCol);
                    String options = cursor.getString(optionsCol);
                    String artwork = cursor.getString(artworkCol);

                    cartItems.add(new CartItem(id, name, price, options, artwork));
                    totalAmount += price;
                }
            }
        }

        adapter = new CartAdapter(cartItems, this::removeItem);
        rvCart.setAdapter(adapter);
        txtSubtotal.setText(String.format(Locale.getDefault(), "LKR %.2f", totalAmount));
    }

    private void removeItem(int position) {
        CartItem item = cartItems.get(position);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_CART, "id = ?", new String[]{String.valueOf(item.getId())});
        
        cartItems.remove(position);
        adapter.notifyItemRemoved(position);
        totalAmount -= item.getTotalPrice();
        txtSubtotal.setText(String.format(Locale.getDefault(), "LKR %.2f", totalAmount));
        Toast.makeText(getContext(), "Item removed", Toast.LENGTH_SHORT).show();
    }
}
