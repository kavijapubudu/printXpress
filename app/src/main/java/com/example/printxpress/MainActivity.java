package com.example.printxpress;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;

import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private Fragment homeFragment, ordersFragment, cartFragment, notificationFragment, accountFragment;
    private Fragment activeFragment;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                // Permission handled if needed
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this, 
            SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createNotificationChannel(this);
        askNotificationPermission();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        
        setupFragments(savedInstanceState, bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment targetFragment;
            String tag;

            bottomNav.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);

            // Add bounce animation
            View itemView = findViewById(id);
            if (itemView != null) {
                Animation bounce = AnimationUtils.loadAnimation(this, R.anim.nav_item_bounce);
                itemView.startAnimation(bounce);
            }

            if (id == R.id.nav_home) {
                if (homeFragment == null) homeFragment = new HomeFragment();
                targetFragment = homeFragment;
                tag = "home";
            } else if (id == R.id.nav_orders) {
                if (ordersFragment == null) ordersFragment = new MyOrdersFragment();
                targetFragment = ordersFragment;
                tag = "orders";
            } else if (id == R.id.nav_cart) {
                if (cartFragment == null) cartFragment = new CartFragment();
                targetFragment = cartFragment;
                tag = "cart";
            } else if (id == R.id.nav_notifications) {
                if (notificationFragment == null) notificationFragment = new NotificationOffersFragment();
                targetFragment = notificationFragment;
                tag = "notifications";
            } else if (id == R.id.nav_account) {
                if (accountFragment == null) accountFragment = new AccountFragment();
                targetFragment = accountFragment;
                tag = "account";
            } else {
                return false;
            }

            if (targetFragment != activeFragment) {
                FragmentManager fm = getSupportFragmentManager();
                FragmentTransaction transaction = fm.beginTransaction();
                
                transaction.setCustomAnimations(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
                );
                
                if (activeFragment != null) {
                    transaction.hide(activeFragment);
                }
                
                if (!targetFragment.isAdded()) {
                    transaction.add(R.id.fragmentContainer, targetFragment, tag);
                } else {
                    transaction.show(targetFragment);
                }
                
                transaction.commit();
                activeFragment = targetFragment;
            }
            return true;
        });

        if (savedInstanceState == null && getIntent().getBooleanExtra("SELECT_CART", false)) {
            bottomNav.setSelectedItemId(R.id.nav_cart);
        }
    }

    private void setupFragments(@Nullable Bundle savedInstanceState, BottomNavigationView bottomNav) {
        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            homeFragment = new HomeFragment();
            activeFragment = homeFragment;
            fm.beginTransaction()
                    .add(R.id.fragmentContainer, homeFragment, "home")
                    .commit();
        } else {
            homeFragment = fm.findFragmentByTag("home");
            ordersFragment = fm.findFragmentByTag("orders");
            cartFragment = fm.findFragmentByTag("cart");
            notificationFragment = fm.findFragmentByTag("notifications");
            accountFragment = fm.findFragmentByTag("account");

            int selectedId = bottomNav.getSelectedItemId();
            if (selectedId == R.id.nav_home) activeFragment = homeFragment;
            else if (selectedId == R.id.nav_orders) activeFragment = ordersFragment;
            else if (selectedId == R.id.nav_cart) activeFragment = cartFragment;
            else if (selectedId == R.id.nav_notifications) activeFragment = notificationFragment;
            else if (selectedId == R.id.nav_account) activeFragment = accountFragment;

            if (activeFragment == null) {
                activeFragment = homeFragment;
            }
        }
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}
