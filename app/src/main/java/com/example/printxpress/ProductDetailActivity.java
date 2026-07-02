package com.example.printxpress;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private Button btnOpt1_1, btnOpt1_2, btnOpt2_1, btnOpt2_2, btnOpt2_3, btnQty1, btnQty2, btnQty3;
    private TextView txtProductName, txtProductPrice, txtAppliedPromo, txtLabel1, txtLabel2, txtLabel3;
    private ImageView imgProduct, imgMainPreview;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private String currentPromo = null;
    private double totalPrice = 0.0;
    private double basePricePerUnit = 5.0;
    private Uri selectedArtworkUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        initViews();
        setupImagePicker();

        String productName = getIntent().getStringExtra("PRODUCT_NAME");
        int productImage = getIntent().getIntExtra("PRODUCT_IMAGE", R.drawable.business_card);
        currentPromo = getIntent().getStringExtra("APPLIED_PROMO");

        if (productName != null) {
            txtProductName.setText(productName);
            setInitialBasePrice(productName);
        }
        imgProduct.setImageResource(productImage);
        imgMainPreview.setImageResource(productImage);

        if (currentPromo != null) {
            txtAppliedPromo.setVisibility(View.VISIBLE);
            txtAppliedPromo.setText(getString(R.string.promo_applied, currentPromo));
        }

        configureUI(productName);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnUploadArtwork).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            String[] mimeTypes = {"image/*", "application/pdf", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"};
            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
            imagePickerLauncher.launch(intent);
        });

        findViewById(R.id.btnAddToCart).setOnClickListener(v -> addToCart());

        findViewById(R.id.btnConfirmDetail).setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, CheckoutActivity.class);
            intent.putExtra("PRODUCT_NAME", txtProductName.getText().toString());
            intent.putExtra("TOTAL_PRICE", totalPrice);
            intent.putExtra("APPLIED_PROMO", currentPromo);
            startActivity(intent);
        });

        setupSelectionListeners();
        calculatePrice();
    }

    private void setInitialBasePrice(String name) {
        if (name.contains("Business Cards")) basePricePerUnit = 5.0;
        else if (name.contains("Posters")) basePricePerUnit = 150.0;
        else if (name.contains("Banners")) basePricePerUnit = 90.0;
        else if (name.contains("Flyers")) basePricePerUnit = 8.0;
        else if (name.contains("Stickers")) basePricePerUnit = 12.0;
        else if (name.contains("Merchandise")) basePricePerUnit = 850.0;
    }

    private void initViews() {
        imgProduct = findViewById(R.id.imgProduct);
        imgMainPreview = findViewById(R.id.imgMainPreview);
        txtProductName = findViewById(R.id.txtProductName);
        txtProductPrice = findViewById(R.id.txtProductPrice);
        txtAppliedPromo = findViewById(R.id.txtAppliedPromo);
        txtLabel1 = findViewById(R.id.txtLabel1);
        txtLabel2 = findViewById(R.id.txtLabel2);
        txtLabel3 = findViewById(R.id.txtLabel3);

        btnOpt1_1 = findViewById(R.id.btnOpt1_1);
        btnOpt1_2 = findViewById(R.id.btnOpt1_2);
        btnOpt2_1 = findViewById(R.id.btnOpt2_1);
        btnOpt2_2 = findViewById(R.id.btnOpt2_2);
        btnOpt2_3 = findViewById(R.id.btnOpt2_3);
        btnQty1 = findViewById(R.id.btnQty1);
        btnQty2 = findViewById(R.id.btnQty2);
        btnQty3 = findViewById(R.id.btnQty3);
    }

    private void setupSelectionListeners() {
        btnOpt2_1.setOnClickListener(v -> { selectOption(btnOpt2_1, btnOpt2_2, btnOpt2_3); calculatePrice(); });
        btnOpt2_2.setOnClickListener(v -> { selectOption(btnOpt2_2, btnOpt2_1, btnOpt2_3); calculatePrice(); });
        btnOpt2_3.setOnClickListener(v -> { selectOption(btnOpt2_3, btnOpt2_1, btnOpt2_2); calculatePrice(); });
        btnQty1.setOnClickListener(v -> { selectOption(btnQty1, btnQty2, btnQty3); calculatePrice(); });
        btnQty2.setOnClickListener(v -> { selectOption(btnQty2, btnQty1, btnQty3); calculatePrice(); });
        btnQty3.setOnClickListener(v -> { selectOption(btnQty3, btnQty1, btnQty2); calculatePrice(); });
    }

    private void configureUI(String productName) {
        if (productName != null && (productName.contains("Merchandise") || productName.contains("Mug") || productName.contains("T-Shirt"))) {
            setupMerchandiseUI();
        } else {
            setupDefaultUI();
        }
    }

    private void setupMerchandiseUI() {
        txtLabel1.setText(R.string.product_type);
        btnOpt1_1.setText("Ceramic Mug");
        btnOpt1_2.setText("Crewneck T-Shirt");
        txtLabel2.setText(R.string.material_label);
        txtLabel3.setText(R.string.quantity);
        btnOpt1_1.setOnClickListener(v -> {
            selectOption(btnOpt1_1, btnOpt1_2);
            basePricePerUnit = 850.0;
            updateMerchMaterial(true);
            calculatePrice();
        });
        btnOpt1_2.setOnClickListener(v -> {
            selectOption(btnOpt1_2, btnOpt1_1);
            basePricePerUnit = 1250.0;
            updateMerchMaterial(false);
            calculatePrice();
        });
        selectOption(btnOpt1_1, btnOpt1_2);
        updateMerchMaterial(true);
        selectOption(btnQty2, btnQty1, btnQty3);
    }

    private void updateMerchMaterial(boolean isMug) {
        if (isMug) {
            btnOpt2_1.setText("Glossy Ceramic");
            btnOpt2_2.setText("Matte Ceramic");
            btnOpt2_3.setVisibility(View.GONE);
            btnQty1.setText("1");
            btnQty2.setText("5");
            btnQty3.setText("20");
        } else {
            btnOpt2_1.setText("100% Cotton");
            btnOpt2_2.setText("Polyester");
            btnOpt2_3.setVisibility(View.VISIBLE);
            btnOpt2_3.setText("Heat Transfer");
            btnQty1.setText("1");
            btnQty2.setText("10");
            btnQty3.setText("50");
        }
        selectOption(btnOpt2_1, btnOpt2_2, btnOpt2_3);
    }

    private void setupDefaultUI() {
        txtLabel1.setText(R.string.paper_type_label);
        btnOpt1_1.setText(R.string.matte);
        btnOpt1_2.setText(R.string.gloss);
        txtLabel2.setText(R.string.edge_style_label);
        btnOpt2_1.setText(R.string.rounded);
        btnOpt2_2.setText("Square");
        btnOpt2_3.setVisibility(View.GONE);
        txtLabel3.setText(R.string.quantity);
        btnQty1.setText("50");
        btnQty2.setText("100");
        btnQty3.setText("500");
        btnOpt1_1.setOnClickListener(v -> { selectOption(btnOpt1_1, btnOpt1_2); calculatePrice(); });
        btnOpt1_2.setOnClickListener(v -> { selectOption(btnOpt1_2, btnOpt1_1); calculatePrice(); });
        selectOption(btnOpt1_1, btnOpt1_2);
        selectOption(btnOpt2_1, btnOpt2_2);
        selectOption(btnQty2, btnQty1, btnQty3);
    }

    private void calculatePrice() {
        double currentUnitBase = basePricePerUnit;
        int quantity = 1;
        if (btnOpt1_2.isSelected()) {
            currentUnitBase += (basePricePerUnit * 0.2);
        }
        if (btnOpt2_2.isSelected()) {
            currentUnitBase += (basePricePerUnit * 0.15);
        } else if (btnOpt2_3.getVisibility() == View.VISIBLE && btnOpt2_3.isSelected()) {
            currentUnitBase += (basePricePerUnit * 0.25);
        }
        
        if (btnQty1.isSelected()) {
            quantity = Integer.parseInt(btnQty1.getText().toString());
        } else if (btnQty2.isSelected()) {
            quantity = Integer.parseInt(btnQty2.getText().toString());
        } else if (btnQty3.isSelected()) {
            quantity = Integer.parseInt(btnQty3.getText().toString());
        }
        totalPrice = currentUnitBase * quantity;
        txtProductPrice.setText(String.format(Locale.getDefault(), "LKR %.2f", totalPrice));
    }

    private void selectOption(Button selected, Button... others) {
        selected.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
        updateButtonStyle(selected, true);
        for (Button other : others) if (other != null) updateButtonStyle(other, false);
    }

    private void updateButtonStyle(Button button, boolean isSelected) {
        button.setSelected(isSelected);
        if (isSelected) {
            button.setBackgroundResource(R.drawable.glass_button_selected_bg);
            button.setTextColor(Color.WHITE);
        } else {
            button.setBackgroundResource(R.drawable.glass_button_bg);
            button.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
        }
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedArtworkUri = result.getData().getData();
                        if (selectedArtworkUri != null) {
                            if (selectedArtworkUri.toString().contains("image")) {
                                imgMainPreview.setImageResource(0);
                                imgMainPreview.setPadding(0, 0, 0, 0);
                                imgMainPreview.setImageURI(selectedArtworkUri);
                                imgMainPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            } else {
                                imgMainPreview.setImageResource(R.drawable.ic_categories);
                                Toast.makeText(this, R.string.doc_uploaded, Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
        );
    }

    private void addToCart() {
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            int userId = sharedPreferences.getInt("userId", -1);
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("product_name", txtProductName.getText().toString());
            values.put("total_price", totalPrice);
            values.put("options", txtLabel1.getText().toString() + ": " + getSelectedOpt1() + ", " + txtLabel2.getText().toString() + ": " + getSelectedOpt2());
            values.put("artwork_uri", selectedArtworkUri != null ? selectedArtworkUri.toString() : "");
            long result = db.insert(DatabaseHelper.TABLE_CART, null, values);
            if (result != -1) {
                Toast.makeText(this, R.string.product_added_cart, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("SELECT_CART", true);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, R.string.fail_add_cart, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            android.util.Log.e("ProductDetail", "Error adding to cart", e);
        }
    }

    private String getSelectedOpt1() {
        if (btnOpt1_1.isSelected()) return btnOpt1_1.getText().toString();
        return btnOpt1_2.getText().toString();
    }

    private String getSelectedOpt2() {
        if (btnOpt2_1.isSelected()) return btnOpt2_1.getText().toString();
        if (btnOpt2_2.isSelected()) return btnOpt2_2.getText().toString();
        return btnOpt2_3.getText().toString();
    }
}
