package com.example.printxpress;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NotificationOffersFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notification_offers, container, false);

        View btnViewAllOffers = view.findViewById(R.id.btnViewAllOffers);
        btnViewAllOffers.setOnClickListener(v -> startActivity(new Intent(getActivity(), OffersActivity.class)));

        view.findViewById(R.id.cardOffer1).setOnClickListener(v -> showOfferDetail("Avurudu Sale", "Celebrate the season with 35% OFF on all items!"));
        view.findViewById(R.id.cardOffer2).setOnClickListener(v -> showOfferDetail("Bulk Discount", "Get 20% OFF when you order in bulk."));

        RecyclerView rvNotifications = view.findViewById(R.id.rvNotifications);
        rvNotifications.setLayoutManager(new LinearLayoutManager(getContext()));
        
        List<NotificationModel> notifications = new ArrayList<>();
        notifications.add(new NotificationModel("Order Confirmed! 📦", "Thank you for choosing PrintXpress. We have received your order. Our team is verifying your design files now.", "Just now", R.drawable.ic_orders));
        notifications.add(new NotificationModel("Now Printing 🖨️", "Great news! Your Business Cards order has cleared verification and is officially on the printing press.", "20 mins ago", R.drawable.ic_palette));
        notifications.add(new NotificationModel("Ready for Pickup! 🏪", "Your posters are ready and waiting for you. Head over to our pickup location at your scheduled time.", "1 hour ago", R.drawable.ic_home));
        notifications.add(new NotificationModel("Out for Delivery 🚚", "Your package is with our courier partner and on its way to your delivery address. Get ready!", "3 hours ago", R.drawable.ic_categories));
        notifications.add(new NotificationModel("Claim Your 20% Discount! 🎉", "Welcome to the family! Use promo code FIRST20 on your first print order.", "5 hours ago", R.drawable.ic_offers));
        notifications.add(new NotificationModel("Weekend Flash Sale is LIVE! ⚡", "Save 15% on all printing orders placed this weekend. Use code FLASH15.", "1 day ago", R.drawable.ic_offers));
        notifications.add(new NotificationModel("Avurudu Merchandise Special 🌸", "Planning festive gifts? Buy 4 customized mugs or T-shirts and get the 5th one free! Code: FESTIVEGIFT", "1 day ago", R.drawable.ic_offers));
        notifications.add(new NotificationModel("Need help with bleed margins? 📐", "Don't let your text get cut off! Check out our quick Design Support gallery for guidelines.", "2 days ago", R.drawable.ic_design));
        notifications.add(new NotificationModel("Finish Your Print Order 🛒", "You left items in your cart. Complete your specifications layout and finalize your order now.", "2 days ago", R.drawable.ic_categories));

        rvNotifications.setAdapter(new NotificationAdapter(notifications));

        return view;
    }

    private void showOfferDetail(String title, String desc) {
        new AlertDialog.Builder(getContext())
                .setTitle(title)
                .setMessage(desc)
                .setPositiveButton("OK", null)
                .show();
    }

    static class NotificationModel {
        String title, body, time;
        int icon;

        NotificationModel(String title, String body, String time, int icon) {
            this.title = title;
            this.body = body;
            this.time = time;
            this.icon = icon;
        }
    }

    static class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {
        private final List<NotificationModel> notifications;

        NotificationAdapter(List<NotificationModel> notifications) {
            this.notifications = notifications;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            NotificationModel notification = notifications.get(position);
            holder.txtTitle.setText(notification.title);
            holder.txtBody.setText(notification.body);
            holder.txtTime.setText(notification.time);
            holder.imgIcon.setImageResource(notification.icon);

            holder.itemView.setOnClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                        .setTitle(notification.title)
                        .setMessage(notification.body)
                        .setPositiveButton("Close", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return notifications.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtTitle, txtBody, txtTime;
            ImageView imgIcon;

            ViewHolder(View itemView) {
                super(itemView);
                txtTitle = itemView.findViewById(R.id.txtNotifyTitle);
                txtBody = itemView.findViewById(R.id.txtNotifyBody);
                txtTime = itemView.findViewById(R.id.txtNotifyTime);
                imgIcon = itemView.findViewById(R.id.imgNotifyIcon);
            }
        }
    }
}
