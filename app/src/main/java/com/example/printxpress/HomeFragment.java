package com.example.printxpress;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.HashMap;
import java.util.Map;

public class HomeFragment extends Fragment {

    private Map<String, CardView> productCards = new HashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    private String activeCategory = "";

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText edtSearch = view.findViewById(R.id.edtSearch);
        TextView txtGreeting = view.findViewById(R.id.txtGreeting);
        View btnCart = view.findViewById(R.id.btnCart);

        btnCart.setOnClickListener(v -> {
            applyClickEffect(v);
            if (getActivity() instanceof MainActivity) {
                ((BottomNavigationView) getActivity().findViewById(R.id.bottomNavigation)).setSelectedItemId(R.id.nav_cart);
            }
        });

        // Personalized Greeting
        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE);
        String userName = prefs.getString("userName", "Friend");
        txtGreeting.setText("Hello, " + userName + "!");

        // Initialize product cards more efficiently
        int[] cardIds = {R.id.cardBusinessCard, R.id.cardPoster, R.id.cardBanner, R.id.cardFlyer, R.id.cardSticker, R.id.cardMerchandise};
        String[] names = {"Business Cards", "Posters", "Banners", "Flyers", "Stickers", "Merchandise"};
        int[] images = {R.drawable.business_card, R.drawable.poster, R.drawable.banner, R.drawable.flyer, R.drawable.sticker, R.drawable.customized_merchandise};
        String[] keys = {"business cards", "posters", "banners", "flyers", "stickers", "merchandise"};

        for (int i = 0; i < cardIds.length; i++) {
            CardView card = view.findViewById(cardIds[i]);
            if (card != null) {
                productCards.put(keys[i], card);
                setupProductClick(card, names[i], images[i]);
            }
        }

        // Setup category clicks
        int[] catIds = {R.id.catCards, R.id.catPosters, R.id.catBanners, R.id.catFlyers, R.id.catStickers, R.id.catGifts};
        for (int i = 0; i < catIds.length; i++) {
            setupCategoryClick(view.findViewById(catIds[i]), keys[i]);
        }

        // Add Search Functionality
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                activeCategory = ""; // Clear category filter if searching
                filterProducts(s.toString().toLowerCase().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterProducts(String query) {
        for (Map.Entry<String, CardView> entry : productCards.entrySet()) {
            CardView card = entry.getValue();
            if (card != null) {
                if (query.isEmpty() || entry.getKey().contains(query)) {
                    card.setVisibility(View.VISIBLE);
                } else {
                    card.setVisibility(View.GONE);
                }
            }
        }
    }

    private void setupProductClick(CardView card, String name, int imageRes) {
        if (card == null) return;
        card.setOnClickListener(v -> {
            applyClickEffect(v);
            v.postDelayed(() -> navigateToDetail(name, imageRes), 100);
        });
    }

    private void setupCategoryClick(LinearLayout categoryLayout, String categoryKey) {
        if (categoryLayout == null) return;
        categoryLayout.setOnClickListener(v -> {
            applyClickEffect(v);
            
            if (activeCategory.equals(categoryKey)) {
                activeCategory = ""; // Toggle off
                filterProducts("");
            } else {
                activeCategory = categoryKey;
                filterProducts(categoryKey);
            }
        });
    }

    private void applyClickEffect(View view) {
        // Haptic Feedback
        view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
        
        // Scale Animation
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(100)
                            .start();
                })
                .start();
    }

    private void navigateToDetail(String name, int imageRes) {
        Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
        intent.putExtra("PRODUCT_NAME", name);
        intent.putExtra("PRODUCT_IMAGE", imageRes);
        startActivity(intent);
    }
}
