package com.example.printxpress;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private DatabaseHelper dbHelper;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        dbHelper = DatabaseHelper.getInstance(this);
        rvOrders = findViewById(R.id.rvOrders);
        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        loadUserId();
        setupRecyclerView();
    }

    private void loadUserId() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);
    }

    private void setupRecyclerView() {
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        List<Order> orders = loadOrders();
        rvOrders.setAdapter(new OrderAdapter(orders));
    }

    private List<Order> loadOrders() {
        List<Order> orders = new ArrayList<>();
        if (userId != -1) {
            try (SQLiteDatabase db = dbHelper.getReadableDatabase();
                 Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_ORDERS + " WHERE user_id = ?", new String[]{String.valueOf(userId)})) {
                
                while (cursor.moveToNext()) {
                    int nameIdx = cursor.getColumnIndex("product_name");
                    int statusIdx = cursor.getColumnIndex("status");
                    int dateIdx = cursor.getColumnIndex("date");
                    int qtyIdx = cursor.getColumnIndex("quantity");
                    int priceIdx = cursor.getColumnIndex("total_price");

                    orders.add(new Order(
                            nameIdx != -1 ? cursor.getString(nameIdx) : "Product",
                            statusIdx != -1 ? cursor.getString(statusIdx) : "Pending",
                            dateIdx != -1 ? cursor.getString(dateIdx) : "Date",
                            qtyIdx != -1 ? cursor.getInt(qtyIdx) : 1,
                            priceIdx != -1 ? cursor.getDouble(priceIdx) : 0.0
                    ));
                }
            } catch (Exception e) {
                android.util.Log.e("OrderHistory", "Error loading orders", e);
            }
        }

        if (orders.isEmpty()) {
            orders.add(new Order("Business Cards", "Delivered", "2023-10-15", 100, 70.0));
            orders.add(new Order("Flyers", "Processing", "2023-10-20", 50, 50.0));
        }

        return orders;
    }

    static class Order {
        String name, status, date;
        int qty;
        double price;

        Order(String name, String status, String date, int qty, double price) {
            this.name = name;
            this.status = status;
            this.date = date;
            this.qty = qty;
            this.price = price;
        }
    }

    static class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
        private final List<Order> orders;

        OrderAdapter(List<Order> orders) {
            this.orders = orders;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Order order = orders.get(position);
            holder.txtName.setText(order.name);
            holder.txtStatus.setText(order.status);
            holder.txtDate.setText(order.date);
            holder.txtQty.setText("Qty: " + order.qty);
            holder.txtPrice.setText("LKR " + String.format("%.2f", order.price));
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtName, txtStatus, txtDate, txtQty, txtPrice;

            ViewHolder(View itemView) {
                super(itemView);
                txtName = itemView.findViewById(R.id.txtProductName);
                txtStatus = itemView.findViewById(R.id.txtOrderStatus);
                txtDate = itemView.findViewById(R.id.txtOrderDate);
                txtQty = itemView.findViewById(R.id.txtOrderQuantity);
                txtPrice = itemView.findViewById(R.id.txtOrderPrice);
            }
        }
    }
}
