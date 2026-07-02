package com.example.printxpress;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> cartItems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onRemoveClick(int position);
    }

    public CartAdapter(List<CartItem> cartItems, OnItemClickListener listener) {
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.txtName.setText(item.getProductName());
        holder.txtOptions.setText(item.getOptions());
        holder.txtPrice.setText(String.format("LKR %.2f", item.getTotalPrice()));

        // Set image based on product name
        if (item.getProductName().contains("Poster")) holder.imgItem.setImageResource(R.drawable.poster);
        else if (item.getProductName().contains("Banner")) holder.imgItem.setImageResource(R.drawable.banner);
        else if (item.getProductName().contains("Flyer")) holder.imgItem.setImageResource(R.drawable.flyer);
        else if (item.getProductName().contains("Sticker")) holder.imgItem.setImageResource(R.drawable.sticker);
        else if (item.getProductName().contains("Merchandise")) holder.imgItem.setImageResource(R.drawable.customized_merchandise);
        else holder.imgItem.setImageResource(R.drawable.business_card);

        holder.btnRemove.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onRemoveClick(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgItem;
        TextView txtName, txtOptions, txtPrice;
        ImageButton btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgItem = itemView.findViewById(R.id.imgCartItem);
            txtName = itemView.findViewById(R.id.txtCartItemName);
            txtOptions = itemView.findViewById(R.id.txtCartItemOptions);
            txtPrice = itemView.findViewById(R.id.txtCartItemPrice);
            btnRemove = itemView.findViewById(R.id.btnRemoveCartItem);
        }
    }
}
