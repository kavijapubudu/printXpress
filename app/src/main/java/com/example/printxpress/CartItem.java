package com.example.printxpress;

public class CartItem {
    private int id;
    private String productName;
    private double totalPrice;
    private String options;
    private String artworkUri;

    public CartItem(int id, String productName, double totalPrice, String options, String artworkUri) {
        this.id = id;
        this.productName = productName;
        this.totalPrice = totalPrice;
        this.options = options;
        this.artworkUri = artworkUri;
    }

    public int getId() { return id; }
    public String getProductName() { return productName; }
    public double getTotalPrice() { return totalPrice; }
    public String getOptions() { return options; }
    public String getArtworkUri() { return artworkUri; }
}
