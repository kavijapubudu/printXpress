package com.example.printxpress;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static DatabaseHelper instance;
    private static final String DATABASE_NAME = "PrintXpress.db";
    private static final int DATABASE_VERSION = 6;

    // Tables
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_ORDERS = "orders";
    public static final String TABLE_ADDRESSES = "addresses";
    public static final String TABLE_DESIGNS = "designs";
    public static final String TABLE_PROMOTIONS = "promotions";
    public static final String TABLE_CART = "cart";
    public static final String TABLE_WISHLIST = "wishlist";
    public static final String TABLE_REVIEWS = "reviews";

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Users Table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "phone_number TEXT, " +
                "email TEXT, " +
                "password TEXT, " +
                "profile_image TEXT, " +
                "loyalty_points INTEGER DEFAULT 0)");

        // 2. Addresses Table
        db.execSQL("CREATE TABLE " + TABLE_ADDRESSES + " (" +
                "address_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "address_line TEXT, " +
                "city TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(user_id))");

        // 3. Products Table
        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " (" +
                "product_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "category TEXT, " +
                "material TEXT, " +
                "size TEXT, " +
                "price REAL, " +
                "specs TEXT, " +
                "sample_image_url TEXT)");

        // 4. Orders Table
        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" +
                "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "product_id INTEGER, " +
                "quantity INTEGER, " +
                "paper_type TEXT, " +
                "custom_text TEXT, " +
                "artwork_url TEXT, " +
                "delivery_method TEXT, " +
                "status TEXT, " +
                "order_date TEXT, " +
                "total_price REAL, " +
                "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(user_id), " +
                "FOREIGN KEY(product_id) REFERENCES " + TABLE_PRODUCTS + "(product_id))");

        // 5. Saved Designs Table
        db.execSQL("CREATE TABLE " + TABLE_DESIGNS + " (" +
                "design_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "design_file_path TEXT, " +
                "design_name TEXT, " +
                "date TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(user_id))");

        // 6. Promotions Table
        db.execSQL("CREATE TABLE " + TABLE_PROMOTIONS + " (" +
                "promo_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "description TEXT, " +
                "discount_percentage REAL)");

        // Cart Table (Additional for app functionality)
        db.execSQL("CREATE TABLE " + TABLE_CART + " (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, product_id INTEGER, product_name TEXT, quantity INTEGER, total_price REAL, options TEXT, artwork_uri TEXT)");

        // Wishlist Table
        db.execSQL("CREATE TABLE " + TABLE_WISHLIST + " (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, product_name TEXT, product_image INTEGER)");

        // Reviews Table
        db.execSQL("CREATE TABLE " + TABLE_REVIEWS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, product_name TEXT, user_name TEXT, rating REAL, comment TEXT, date TEXT)");

        // Create Indices
        db.execSQL("CREATE INDEX idx_orders_user ON " + TABLE_ORDERS + " (user_id)");
        db.execSQL("CREATE INDEX idx_cart_user ON " + TABLE_CART + " (user_id)");
        db.execSQL("CREATE INDEX idx_addresses_user ON " + TABLE_ADDRESSES + " (user_id)");

        seedData(db);
    }

    private void seedData(SQLiteDatabase db) {
        // Seed initial products with new schema
        db.execSQL("INSERT INTO " + TABLE_PRODUCTS + " (name, category, material, size, price, specs, sample_image_url) VALUES " +
                "('Business Cards', 'Stationery', 'Matte Paper', '3.5x2 inch', 70.0, 'Premium quality', 'business')");
        db.execSQL("INSERT INTO " + TABLE_PRODUCTS + " (name, category, material, size, price, specs, sample_image_url) VALUES " +
                "('Flyers', 'Marketing', 'Glossy Paper', 'A4', 50.0, 'Full color print', 'flyer')");
        db.execSQL("INSERT INTO " + TABLE_PRODUCTS + " (name, category, material, size, price, specs, sample_image_url) VALUES " +
                "('Custom T-shirt', 'Apparel', 'Cotton', 'L', 30.0, 'Heat press design', 'tshirt')");

        // Seed a Default User
        db.execSQL("INSERT INTO " + TABLE_USERS + " (name, email, phone_number, password, loyalty_points) VALUES ('admin', 'admin@printxpress.com', '0771234567', '123', 500)");

        // Seed initial promotions
        db.execSQL("INSERT INTO " + TABLE_PROMOTIONS + " (title, description, discount_percentage) VALUES ('Festive Design Discount', 'Get 20% off on all festive designs', 20.0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADDRESSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DESIGNS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROMOTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WISHLIST);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REVIEWS);
        onCreate(db);
    }
}
