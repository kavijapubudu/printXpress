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

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.WishlistViewHolder> {

    private List<WishlistItem> wishlistItems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(WishlistItem item);
        void onRemoveClick(int position);
    }

    public WishlistAdapter(List<WishlistItem> wishlistItems, OnItemClickListener listener) {
        this.wishlistItems = wishlistItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WishlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wishlist, parent, false);
        return new WishlistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WishlistViewHolder holder, int position) {
        WishlistItem item = wishlistItems.get(position);
        holder.txtName.setText(item.getProductName());
        holder.imgItem.setImageResource(item.getProductImage());

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onItemClick(wishlistItems.get(pos));
            }
        });
        holder.btnRemove.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onRemoveClick(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return wishlistItems.size();
    }

    public static class WishlistViewHolder extends RecyclerView.ViewHolder {
        ImageView imgItem;
        TextView txtName;
        ImageButton btnRemove;

        public WishlistViewHolder(@NonNull View itemView) {
            super(itemView);
            imgItem = itemView.findViewById(R.id.imgWishlistItem);
            txtName = itemView.findViewById(R.id.txtWishlistItemName);
            btnRemove = itemView.findViewById(R.id.btnRemoveWishlist);
        }
    }

    public static class WishlistItem {
        private int id;
        private String productName;
        private int productImage;

        public WishlistItem(int id, String productName, int productImage) {
            this.id = id;
            this.productName = productName;
            this.productImage = productImage;
        }

        public int getId() { return id; }
        public String getProductName() { return productName; }
        public int getProductImage() { return productImage; }
    }
}
