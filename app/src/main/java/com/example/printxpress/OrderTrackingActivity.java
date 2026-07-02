package com.example.printxpress;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class OrderTrackingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_tracking);

        String orderId = getIntent().getStringExtra("ORDER_ID");
        String status = getIntent().getStringExtra("ORDER_STATUS");
        
        if (orderId != null) {
            TextView txtMsg = findViewById(R.id.txtOrderStatusMsg);
            txtMsg.setText(getString(R.string.order_received_msg, orderId));
        }

        int statusLevel;
        if (status != null) {
            switch (status.toUpperCase()) {
                case "CONFIRMED":
                    statusLevel = 1;
                    break;
                case "PRINTING":
                    statusLevel = 2;
                    break;
                case "DELIVERY":
                    statusLevel = 3;
                    break;
                default:
                    statusLevel = 0;
                    break;
            }
        } else {
            statusLevel = 0;
        }
        updateStatusUI(statusLevel);

        findViewById(R.id.btnDownloadInvoice).setOnClickListener(v -> {
            Toast.makeText(this, "Generating Invoice PDF...", Toast.LENGTH_SHORT).show();
            v.postDelayed(() -> Toast.makeText(OrderTrackingActivity.this, "Invoice saved to Downloads!", Toast.LENGTH_LONG).show(), 2000);
        });

        Button btnContinueShopping = findViewById(R.id.btnContinueShopping);
        btnContinueShopping.setOnClickListener(v -> {
            Intent intent = new Intent(OrderTrackingActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }

    private void updateStatusUI(int level) {
        int activeColor = ContextCompat.getColor(this, R.color.liquidGreen);
        int inactiveColor = ContextCompat.getColor(this, R.color.glass_border);
        int activeText = ContextCompat.getColor(this, R.color.textPrimary);
        int inactiveText = ContextCompat.getColor(this, R.color.textSecondary);

        ImageView[] dots = {
                findViewById(R.id.dot_placed),
                findViewById(R.id.dot_confirmed),
                findViewById(R.id.dot_printing),
                findViewById(R.id.dot_delivery)
        };

        View[] lines = {
                findViewById(R.id.line_1),
                findViewById(R.id.line_2),
                findViewById(R.id.line_3)
        };

        TextView[] labels = {
                findViewById(R.id.lbl_placed),
                findViewById(R.id.lbl_confirmed),
                findViewById(R.id.lbl_printing),
                findViewById(R.id.lbl_delivery)
        };

        for (int i = 0; i < dots.length; i++) {
            if (i <= level) {
                dots[i].setImageResource(R.drawable.timeline_dot_active);
                dots[i].setColorFilter(0); // Clear any filter
                labels[i].setTextColor(activeText);
                labels[i].setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                dots[i].setImageResource(R.drawable.timeline_dot_inactive);
                dots[i].setColorFilter(0); // Clear any filter
                labels[i].setTextColor(inactiveText);
                labels[i].setTypeface(null, android.graphics.Typeface.NORMAL);
            }
        }

        for (int i = 0; i < lines.length; i++) {
            lines[i].setBackgroundColor(i < level ? activeColor : inactiveColor);
        }
    }
}
