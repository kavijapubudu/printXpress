package com.example.printxpress;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class OffersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offers);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rvAllOffers = findViewById(R.id.rvAllOffers);
        rvAllOffers.setLayoutManager(new LinearLayoutManager(this));

        List<Offer> offers = new ArrayList<>();
        
        offers.add(new Offer("Welcome to PrintXpress! 🎉", "20% OFF", 
                "Get a premium start on your branding. Place your first order for business cards, flyers, or custom merchandise and save 20% instantly.", 
                "FIRST20", "Valid for new registered users only; no minimum order value.", R.drawable.business_card, "Home"));

        offers.add(new Offer("Corporate Bulk Saver 👔", "LKR 2,500 OFF", 
                "Upgrade your company's physical presence. Order bulk Business Cards or Flyers and enjoy massive savings + Free Delivery.", 
                "CORP10K", "Minimum order value of LKR 10,000 required.", R.drawable.flyer, "Business Cards"));

        offers.add(new Offer("Avurudu & Festive Gift Bundle 🌸", "Buy 4 Get 1 FREE", 
                "Perfect for corporate gifting or family celebrations. Customize premium ceramic mugs or 100% cotton T-shirts.", 
                "FESTIVEGIFT", "Lowest-priced item in the cart will be free.", R.drawable.customized_merchandise, "Merchandise"));

        offers.add(new Offer("Entrepreneur Starter Kit 🚀", "15% OFF", 
                "Launching a new venture? Order your Banners, Stickers, and Business Cards together to unlock this exclusive discount.", 
                "STARTUPPACK", "Must include items from at least three different categories.", R.drawable.banner, "Banners"));

        offers.add(new Offer("Mega Event Display Offer 📢", "10% OFF", 
                "Make your booth stand out. Get premium quality Pull-up Banners and A1/A2 Posters with vivid color accuracy.", 
                "EVENTPROMO", "Valid on 440gsm flex banners and photo paper posters only.", R.drawable.poster, "Posters"));

        offers.add(new Offer("Weekend Printing Flash Sale ⚡", "15% OFF", 
                "Got an urgent print job? Submit your designs over the weekend and get a 15% discount on your entire order.", 
                "FLASH15", "Valid only between Friday 6:00 PM and Sunday 11:59 PM.", R.drawable.sticker, "Home"));

        offers.add(new Offer("Brand Sticker Blast 🏷️", "Buy 10 Get 2 FREE", 
                "Perfect for product labeling. High-quality PVC waterproof vinyl stickers cut to any custom shape you need.", 
                "STICKIT", "Applicable for die-cut sheet sticker orders only.", R.drawable.sticker, "Stickers"));

        offers.add(new Offer("Free Islandwide Delivery 🚚", "FREE DELIVERY", 
                "Skip the queue and the pickup hassle. Place any order above LKR 5,000 and we deliver straight to your doorstep.", 
                "FREESHIP", "Minimum cart value must be LKR 5,000 or above.", R.drawable.banner, "Home"));

        offers.add(new Offer("Small Business Growth Booster 📈", "LKR 1,500 OFF", 
                "Helping small businesses look professional. Save big when you print custom tags, flyers, and business cards together.", 
                "GROWBIG", "Minimum order value of LKR 6,000 required.", R.drawable.business_card, "Business Cards"));

        offers.add(new Offer("Student Project Support Pack 🎓", "12% OFF", 
                "Submitting an assignment or academic poster? Use your student discount for budget-friendly printing.", 
                "CAMPUS12", "Must present a valid student ID upon pickup/delivery.", R.drawable.poster, "Posters"));

        rvAllOffers.setAdapter(new OffersAdapter(offers));
    }

    static class Offer {
        String title, discount, description, promoCode, terms, target;
        int image;

        Offer(String title, String discount, String description, String promoCode, String terms, int image, String target) {
            this.title = title;
            this.discount = discount;
            this.description = description;
            this.promoCode = promoCode;
            this.terms = terms;
            this.image = image;
            this.target = target;
        }
    }

    static class OffersAdapter extends RecyclerView.Adapter<OffersAdapter.ViewHolder> {
        private final List<Offer> offers;

        OffersAdapter(List<Offer> offers) {
            this.offers = offers;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_offer_full, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Offer offer = offers.get(position);
            holder.txtTitle.setText(offer.title);
            holder.txtDiscount.setText(offer.discount);
            holder.txtDesc.setText(offer.description);
            holder.txtPromo.setText("Code: " + offer.promoCode);
            holder.txtTerms.setText("* " + offer.terms);
            holder.imgOffer.setImageResource(offer.image);
            
            holder.btnClaim.setOnClickListener(v -> {
                Toast.makeText(v.getContext(), "Offer Applied: " + offer.promoCode, Toast.LENGTH_SHORT).show();
                
                Intent intent;
                if (offer.target.equals("Home")) {
                    intent = new Intent(v.getContext(), MainActivity.class);
                } else {
                    intent = new Intent(v.getContext(), ProductDetailActivity.class);
                    intent.putExtra("PRODUCT_NAME", offer.target);
                    intent.putExtra("PRODUCT_IMAGE", offer.image);
                    intent.putExtra("APPLIED_PROMO", offer.promoCode);
                }
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                v.getContext().startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return offers.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtTitle, txtDiscount, txtDesc, txtPromo, txtTerms;
            ImageView imgOffer;
            Button btnClaim;

            ViewHolder(View itemView) {
                super(itemView);
                txtTitle = itemView.findViewById(R.id.txtOfferTitle);
                txtDiscount = itemView.findViewById(R.id.txtOfferDiscount);
                txtDesc = itemView.findViewById(R.id.txtOfferDesc);
                txtPromo = itemView.findViewById(R.id.txtPromoCode);
                txtTerms = itemView.findViewById(R.id.txtTerms);
                imgOffer = itemView.findViewById(R.id.imgOffer);
                btnClaim = itemView.findViewById(R.id.btnClaimOffer);
            }
        }
    }
}
