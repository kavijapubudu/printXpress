package com.example.printxpress;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersFragment extends Fragment {

    private RecyclerView rvMyOrders;
    private MyOrdersAdapter adapter;
    private List<OrderModel> allOrders;
    private List<OrderModel> filteredOrders;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_orders, container, false);

        rvMyOrders = view.findViewById(R.id.rvMyOrders);
        EditText edtSearch = view.findViewById(R.id.edtSearch);
        Button btnCancelActive = view.findViewById(R.id.btnCancelActive);
        Button btnEditActive = view.findViewById(R.id.btnEditActive);

        btnCancelActive.setOnClickListener(v -> Toast.makeText(getContext(), "Active Order Cancelled", Toast.LENGTH_SHORT).show());
        btnEditActive.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            intent.putExtra("PRODUCT_NAME", "Business Cards");
            intent.putExtra("PRODUCT_IMAGE", R.drawable.business_card);
            startActivity(intent);
        });

        setupRecyclerView();

        // Add Search Functionality
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void filter(String text) {
        filteredOrders.clear();
        for (OrderModel item : allOrders) {
            if (item.name.toLowerCase().contains(text.toLowerCase())) {
                filteredOrders.add(item);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void setupRecyclerView() {
        rvMyOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        allOrders = new ArrayList<>();
        allOrders.add(new OrderModel("Business Cards", "Printing", "Matte", "100 Qty", "#2E86C1", R.drawable.badge_bg_blue, R.drawable.business_card));
        allOrders.add(new OrderModel("Event Posters", "Delivered", "Glossy", "10 Qty", "#1D8348", R.drawable.badge_bg_green, R.drawable.poster));
        allOrders.add(new OrderModel("Company Banners", "Confirmed", "Vinyl", "2 Qty", "#F39C12", R.drawable.badge_bg_blue, R.drawable.banner));
        allOrders.add(new OrderModel("Promo Stickers", "Delivered", "Sheet", "500 Qty", "#1D8348", R.drawable.badge_bg_green, R.drawable.sticker));

        filteredOrders = new ArrayList<>(allOrders);

        adapter = new MyOrdersAdapter(filteredOrders, position -> {
            // Handle Cancel
            OrderModel removedItem = filteredOrders.get(position);
            allOrders.remove(removedItem);
            filteredOrders.remove(position);
            adapter.notifyItemRemoved(position);
            Toast.makeText(getContext(), "Order Cancelled", Toast.LENGTH_SHORT).show();
        }, position -> {
            // Handle Edit
            OrderModel order = filteredOrders.get(position);
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            intent.putExtra("PRODUCT_NAME", order.name);
            intent.putExtra("PRODUCT_IMAGE", order.imageRes);
            startActivity(intent);
        });
        
        rvMyOrders.setAdapter(adapter);
    }

    static class OrderModel {
        String name, status, material, qty, statusColor;
        int statusBg, imageRes;

        OrderModel(String name, String status, String material, String qty, String statusColor, int statusBg, int imageRes) {
            this.name = name;
            this.status = status;
            this.material = material;
            this.qty = qty;
            this.statusColor = statusColor;
            this.statusBg = statusBg;
            this.imageRes = imageRes;
        }
    }

    interface OrderActionListener {
        void onAction(int position);
    }

    static class MyOrdersAdapter extends RecyclerView.Adapter<MyOrdersAdapter.ViewHolder> {
        private final List<OrderModel> orders;
        private final OrderActionListener onCancel, onEdit;

        MyOrdersAdapter(List<OrderModel> orders, OrderActionListener onCancel, OrderActionListener onEdit) {
            this.orders = orders;
            this.onCancel = onCancel;
            this.onEdit = onEdit;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_my_order, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            OrderModel order = orders.get(position);
            holder.txtName.setText(order.name);
            holder.txtStatus.setText(order.status);
            holder.txtStatus.setBackgroundResource(order.statusBg);
            holder.txtStatus.setTextColor(android.graphics.Color.parseColor(order.statusColor));
            holder.imgProduct.setImageResource(order.imageRes);
            holder.txtMaterial.setText(order.material);
            holder.txtQty.setText(order.qty);

            // Expand/Collapse with animation
            holder.itemView.setOnClickListener(v -> {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                boolean isVisible = holder.layoutTracking.getVisibility() == View.VISIBLE;
                
                if (isVisible) {
                    holder.layoutTracking.animate().alpha(0f).setDuration(200).withEndAction(() -> {
                        holder.layoutTracking.setVisibility(View.GONE);
                    }).start();
                } else {
                    holder.layoutTracking.setVisibility(View.VISIBLE);
                    holder.layoutTracking.setAlpha(0f);
                    holder.layoutTracking.animate().alpha(1f).setDuration(300).start();
                }
            });

            // Hide actions if delivered
            if ("Delivered".equalsIgnoreCase(order.status)) {
                holder.btnCancel.setVisibility(View.GONE);
                holder.btnEdit.setText("Reorder");
            } else {
                holder.btnCancel.setVisibility(View.VISIBLE);
                holder.btnEdit.setText("Edit Details");
            }

            holder.btnCancel.setOnClickListener(v -> onCancel.onAction(holder.getBindingAdapterPosition()));
            holder.btnEdit.setOnClickListener(v -> onEdit.onAction(holder.getBindingAdapterPosition()));
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtName, txtStatus, txtMaterial, txtQty;
            ImageView imgProduct;
            Button btnCancel, btnEdit;
            View layoutTracking;

            ViewHolder(View itemView) {
                super(itemView);
                txtName = itemView.findViewById(R.id.txtProductName);
                txtStatus = itemView.findViewById(R.id.txtStatusBadge);
                imgProduct = itemView.findViewById(R.id.imgProduct);
                txtMaterial = itemView.findViewById(R.id.txtMaterial);
                txtQty = itemView.findViewById(R.id.txtQty);
                btnCancel = itemView.findViewById(R.id.btnCancelOrder);
                btnEdit = itemView.findViewById(R.id.btnEditOrder);
                layoutTracking = itemView.findViewById(R.id.layoutTracking);
            }
        }
    }
}
