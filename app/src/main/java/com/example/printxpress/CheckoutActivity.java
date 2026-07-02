package com.example.printxpress;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;
import java.util.Objects;

public class CheckoutActivity extends AppCompatActivity {

    private LinearLayout payVisa, payMaster, payPaypal, payCash;
    private LinearLayout deliveryPickup, deliveryHome;
    private TextView txtAddressLabel, txtDeliveryAddress, txtDeliveryFee, txtTotalAmount, txtPromoStatus;
    private View layoutCardDetails;
    private ImageView imgCardTypeLogo;
    private EditText edtExpiry, edtPromoCode;
    private Button btnApplyPromo;
    
    private String selectedDelivery = "Pickup";
    private double basePrice = 500;
    private double finalPrice = 500;
    private double discount = 0;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        dbHelper = DatabaseHelper.getInstance(this);
        initViews();
        setupData();
        setupClickListeners();
        setupExpiryFormatter();
    }

    private void initViews() {
        payVisa = findViewById(R.id.payCardVisa);
        payMaster = findViewById(R.id.payCardMaster);
        payPaypal = findViewById(R.id.payCardPaypal);
        payCash = findViewById(R.id.payCardCash);

        deliveryPickup = findViewById(R.id.deliveryCardPickup);
        deliveryHome = findViewById(R.id.deliveryCardHome);
        
        txtAddressLabel = findViewById(R.id.txtAddressLabel);
        txtDeliveryAddress = findViewById(R.id.txtDeliveryAddress);
        txtDeliveryFee = findViewById(R.id.txtDeliveryFee);
        txtTotalAmount = findViewById(R.id.txtTotalAmount);
        txtPromoStatus = findViewById(R.id.txtPromoStatus);
        edtPromoCode = findViewById(R.id.edtPromoCode);
        btnApplyPromo = findViewById(R.id.btnApplyPromo);

        layoutCardDetails = findViewById(R.id.layoutCardDetails);
        imgCardTypeLogo = findViewById(R.id.imgCardTypeLogo);
        edtExpiry = findViewById(R.id.edtExpiry);
        
        layoutCardDetails.setVisibility(View.VISIBLE);
    }

    private void setupExpiryFormatter() {
        edtExpiry.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String input = s.toString();
                if (input.length() == 2 && before < count) {
                    edtExpiry.setText(String.format(Locale.US, "%s/", input));
                    edtExpiry.setSelection(edtExpiry.getText().length());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupData() {
        TextView txtProductName = findViewById(R.id.txtProductName);
        ImageView imgProduct = findViewById(R.id.imgProduct);

        String productName = getIntent().getStringExtra("PRODUCT_NAME");
        basePrice = getIntent().getDoubleExtra("TOTAL_PRICE", 500.0);
        finalPrice = basePrice;

        if (productName != null) {
            txtProductName.setText(productName);
            if (productName.contains("Poster")) imgProduct.setImageResource(R.drawable.poster);
            else if (productName.contains("Banner")) imgProduct.setImageResource(R.drawable.banner);
            else if (productName.contains("Flyer")) imgProduct.setImageResource(R.drawable.flyer);
            else if (productName.contains("Sticker")) imgProduct.setImageResource(R.drawable.sticker);
            else if (productName.contains("Merchandise")) imgProduct.setImageResource(R.drawable.customized_merchandise);
            else imgProduct.setImageResource(R.drawable.business_card);
        }

        updateTotalPrice();
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        payVisa.setOnClickListener(v -> {
            selectPayment(payVisa, payMaster, payPaypal, payCash);
            layoutCardDetails.setVisibility(View.VISIBLE);
            imgCardTypeLogo.setImageResource(R.drawable.visa);
        });
        
        payMaster.setOnClickListener(v -> {
            selectPayment(payMaster, payVisa, payPaypal, payCash);
            layoutCardDetails.setVisibility(View.VISIBLE);
            imgCardTypeLogo.setImageResource(R.drawable.mastercard);
        });
        
        payPaypal.setOnClickListener(v -> {
            selectPayment(payPaypal, payVisa, payMaster, payCash);
            layoutCardDetails.setVisibility(View.GONE);
        });
        
        payCash.setOnClickListener(v -> {
            selectPayment(payCash, payVisa, payMaster, payPaypal);
            layoutCardDetails.setVisibility(View.GONE);
        });

        deliveryPickup.setOnClickListener(v -> selectDelivery("Pickup", deliveryPickup, deliveryHome));
        deliveryHome.setOnClickListener(v -> selectDelivery("Home Delivery", deliveryHome, deliveryPickup));

        btnApplyPromo.setOnClickListener(v -> {
            String code = edtPromoCode.getText().toString().trim();
            if (code.equalsIgnoreCase("PRINT20")) {
                discount = finalPrice * 0.20;
                txtPromoStatus.setText(R.string.promo_applied_discount);
                txtPromoStatus.setVisibility(View.VISIBLE);
                updateTotalPrice();
            } else {
                Toast.makeText(this, "Invalid Promo Code", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnPlaceOrder).setOnClickListener(v -> {
            Button btn = (Button) v;
            btn.setEnabled(false);
            btn.setText(R.string.processing_payment);

            new Handler().postDelayed(() -> {
                saveOrderToDb();
                Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show();
                NotificationHelper.showOrderNotification(this, 
                        "Order Placed Successfully! 📦", 
                        "Your order has been received and is being processed.");

                Intent intent = new Intent(this, OrderTrackingActivity.class);
                intent.putExtra("ORDER_ID", "PX" + System.currentTimeMillis() % 1000000);
                startActivity(intent);
                finish();
            }, 2000);
        });
    }

    private void updateTotalPrice() {
        double total = finalPrice - discount;
        txtTotalAmount.setText(String.format(Locale.getDefault(), "LKR %.2f", total));
    }

    private void selectPayment(LinearLayout selected, LinearLayout... others) {
        selected.setBackgroundResource(R.drawable.payment_card_selected_bg);
        TextView selectedText = (TextView) selected.getChildAt(1);
        if (selectedText != null) selectedText.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));

        for (LinearLayout other : others) {
            other.setBackgroundResource(R.drawable.payment_card_bg);
            TextView otherText = (TextView) other.getChildAt(1);
            if (otherText != null) otherText.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
        }
    }

    private void selectDelivery(String method, LinearLayout selected, LinearLayout other) {
        selectedDelivery = method;
        selected.setBackgroundResource(R.drawable.payment_card_selected_bg);
        other.setBackgroundResource(R.drawable.payment_card_bg);

        TextView selectedText = (TextView) selected.getChildAt(1);
        if (selectedText != null) selectedText.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));

        TextView otherText = (TextView) other.getChildAt(1);
        if (otherText != null) otherText.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));

        if (Objects.equals(method, "Pickup")) {
            txtAddressLabel.setText(R.string.store_pickup_address);
            txtDeliveryAddress.setText(R.string.hq_address);
            txtDeliveryFee.setText(R.string.free);
            txtDeliveryFee.setTextColor(ContextCompat.getColor(this, R.color.liquidGreen));
            finalPrice = basePrice;
        } else {
            txtAddressLabel.setText(R.string.home_delivery_address);
            updateToHomeAddress();
            txtDeliveryFee.setText("LKR 150.00");
            txtDeliveryFee.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            finalPrice = basePrice + 150;
        }
        updateTotalPrice();
    }

    private void updateToHomeAddress() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);
        if (userId != -1) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.rawQuery("SELECT address_line, city FROM " + DatabaseHelper.TABLE_ADDRESSES + " WHERE user_id = ?", new String[]{"" + userId})) {
                if (cursor.moveToFirst()) {
                    String address = cursor.getString(0) + ", " + cursor.getString(1);
                    txtDeliveryAddress.setText(address);
                } else {
                    txtDeliveryAddress.setText("No saved address. Please update your profile.");
                }
            }
        }
    }

    private void saveOrderToDb() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = sp.getInt("userId", -1);

        double totalToPay = finalPrice - discount;
        values.put("user_id", userId);
        // Using -1 for product_id as a placeholder if we don't have it, 
        // or we could look it up by product_name
        values.put("product_id", -1); 
        values.put("quantity", 1); // Default quantity
        values.put("total_price", totalToPay);
        values.put("status", "Received");
        values.put("delivery_method", selectedDelivery);
        values.put("order_date", new java.util.Date().toString());

        db.insert(DatabaseHelper.TABLE_ORDERS, null, values);

        if (userId != -1) {
            int pointsEarned = (int) (totalToPay / 10);
            db.execSQL("UPDATE " + DatabaseHelper.TABLE_USERS + " SET loyalty_points = loyalty_points + ? WHERE user_id = ?", new Object[]{pointsEarned, userId});
        }
    }
}
