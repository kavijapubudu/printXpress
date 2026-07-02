package com.example.printxpress;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class AccountFragment extends Fragment {

    private ImageView imgProfile;
    private TextView txtProfileName, txtProfileEmail, txtProfilePhone, txtAddress1, txtAddress2, txtLoyaltyPoints;
    private DatabaseHelper dbHelper;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private View layoutAddress2, dividerAddress;
    private Button btnAddAddress;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        dbHelper = DatabaseHelper.getInstance(getContext());
        imgProfile = view.findViewById(R.id.imgProfile);
        txtProfileName = view.findViewById(R.id.txtProfileName);
        txtProfileEmail = view.findViewById(R.id.txtProfileEmail);
        txtProfilePhone = view.findViewById(R.id.txtProfilePhone);
        txtAddress1 = view.findViewById(R.id.txtAddress1);
        txtAddress2 = view.findViewById(R.id.txtAddress2);
        txtLoyaltyPoints = view.findViewById(R.id.txtLoyaltyPoints);
        
        Button btnLogout = view.findViewById(R.id.btnLogout);
        View cardMenuProfile = view.findViewById(R.id.cardMenuProfile);
        View cardMenuAddresses = view.findViewById(R.id.cardMenuAddresses);
        View cardMenuDesigns = view.findViewById(R.id.cardMenuDesigns);
        View cardMenuSupport = view.findViewById(R.id.cardMenuSupport);
        SwitchMaterial switchDarkMode = view.findViewById(R.id.switchDarkMode);
        
        layoutAddress2 = view.findViewById(R.id.layoutAddress2);
        dividerAddress = view.findViewById(R.id.dividerAddress);
        btnAddAddress = view.findViewById(R.id.btnAddAddress);

        btnAddAddress.setOnClickListener(v -> {
            if (layoutAddress2.getVisibility() == View.GONE) {
                layoutAddress2.setVisibility(View.VISIBLE);
                dividerAddress.setVisibility(View.VISIBLE);
                btnAddAddress.setVisibility(View.GONE);
            }
        });

        if (getActivity() != null) {
            SharedPreferences settingsPref = getActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
            boolean isDarkMode = settingsPref.getBoolean("DarkMode", false);
            switchDarkMode.setChecked(isDarkMode);

            switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                SharedPreferences.Editor editor = settingsPref.edit();
                editor.putBoolean("DarkMode", isChecked);
                editor.apply();

                buttonView.postDelayed(() -> {
                    if (isChecked) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    } else {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    }
                }, 200);
            });
        }

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null && getActivity() != null) {
                            imgProfile.setImageURI(imageUri);
                            saveProfileImage(imageUri.toString());
                            try {
                                getActivity().getContentResolver().takePersistableUriPermission(imageUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (Exception ignored) { }
                        }
                    }
                }
        );

        cardMenuProfile.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            startActivity(new Intent(getActivity(), ProfileActivity.class));
        });

        cardMenuAddresses.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            startActivity(new Intent(getActivity(), AddressActivity.class));
        });

        cardMenuDesigns.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            startActivity(new Intent(getActivity(), SavedDesignsActivity.class));
        });

        cardMenuSupport.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            String url = "https://api.whatsapp.com/send?phone=+94771234567&text=Hello printXpress, I need some help!";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });

        imgProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        loadUserProfile();

        btnLogout.setOnClickListener(v -> {
            FragmentActivity activity = getActivity();
            if (activity != null) {
                SharedPreferences sharedPreferences = activity.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.clear();
                editor.apply();

                Intent intent = new Intent(activity, LoginActivity.class);
                startActivity(intent);
                activity.finish();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void saveProfileImage(String uri) {
        if (getActivity() == null) return;
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);
        if (userId != -1) {
            try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
                ContentValues values = new ContentValues();
                values.put("profile_image", uri);
                db.update(DatabaseHelper.TABLE_USERS, values, "user_id = ?", new String[]{"" + userId});
                Toast.makeText(getContext(), "Profile image updated", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                android.util.Log.e("AccountFragment", "Error saving profile image", e);
            }
        }
    }

    private void loadUserProfile() {
        if (getActivity() == null) return;
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);

        if (userId != -1) {
            try (SQLiteDatabase db = dbHelper.getReadableDatabase()) {
                try (Cursor userCursor = db.rawQuery("SELECT name, email, phone_number, profile_image, loyalty_points FROM " + DatabaseHelper.TABLE_USERS + " WHERE user_id = ?", new String[]{"" + userId})) {
                    if (userCursor.moveToFirst()) {
                        int nameIdx = userCursor.getColumnIndex("name");
                        int emailIdx = userCursor.getColumnIndex("email");
                        int phoneIdx = userCursor.getColumnIndex("phone_number");
                        int imgIdx = userCursor.getColumnIndex("profile_image");
                        int pointsIdx = userCursor.getColumnIndex("loyalty_points");

                        if (nameIdx != -1) txtProfileName.setText(userCursor.getString(nameIdx));
                        if (emailIdx != -1) txtProfileEmail.setText(userCursor.getString(emailIdx));
                        if (phoneIdx != -1) txtProfilePhone.setText(userCursor.getString(phoneIdx));
                        if (pointsIdx != -1) txtLoyaltyPoints.setText(getString(R.string.points_display, userCursor.getInt(pointsIdx)));
                        
                        if (imgIdx != -1) {
                            String imgUri = userCursor.getString(imgIdx);
                            if (imgUri != null && !imgUri.isEmpty()) {
                                imgProfile.setImageURI(Uri.parse(imgUri));
                            }
                        }
                    }
                }
                
                try (Cursor addrCursor = db.rawQuery("SELECT address_line, city FROM " + DatabaseHelper.TABLE_ADDRESSES + " WHERE user_id = ?", new String[]{"" + userId})) {
                    if (addrCursor.moveToFirst()) {
                        String fullAddress = addrCursor.getString(0) + ", " + addrCursor.getString(1);
                        txtAddress1.setText(fullAddress);
                        
                        if (addrCursor.moveToNext()) {
                            String fullAddress2 = addrCursor.getString(0) + ", " + addrCursor.getString(1);
                            txtAddress2.setText(fullAddress2);
                            layoutAddress2.setVisibility(View.VISIBLE);
                            dividerAddress.setVisibility(View.VISIBLE);
                            btnAddAddress.setVisibility(View.GONE);
                        } else {
                            layoutAddress2.setVisibility(View.GONE);
                            dividerAddress.setVisibility(View.GONE);
                            btnAddAddress.setVisibility(View.VISIBLE);
                        }
                    } else {
                        txtAddress1.setText(R.string.set_primary_address);
                        layoutAddress2.setVisibility(View.GONE);
                        dividerAddress.setVisibility(View.GONE);
                        btnAddAddress.setVisibility(View.VISIBLE);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("AccountFragment", "Error loading user profile", e);
            }
        }
    }
}
