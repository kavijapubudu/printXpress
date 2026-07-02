package com.example.printxpress;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SavedDesignsActivity extends AppCompatActivity {

    private RecyclerView rvDesigns;
    private DatabaseHelper dbHelper;
    private int userId = -1;
    private List<Design> designList;
    private DesignAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_designs);

        dbHelper = DatabaseHelper.getInstance(this);
        rvDesigns = findViewById(R.id.rvDesigns);
        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        loadUserId();
        setupRecyclerView();
    }

    private void loadUserId() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);
    }

    private void setupRecyclerView() {
        rvDesigns.setLayoutManager(new LinearLayoutManager(this));
        designList = loadDesigns();
        adapter = new DesignAdapter(this, designList);
        rvDesigns.setAdapter(adapter);
    }

    private List<Design> loadDesigns() {
        List<Design> designs = new ArrayList<>();
        if (userId != -1) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_DESIGNS + " WHERE user_id = ?", new String[]{String.valueOf(userId)});
            
            while (cursor.moveToNext()) {
                int idIdx = cursor.getColumnIndex("design_id");
                int nameIdx = cursor.getColumnIndex("design_name");
                int dateIdx = cursor.getColumnIndex("date");
                designs.add(new Design(
                        idIdx != -1 ? cursor.getInt(idIdx) : -1,
                        nameIdx != -1 ? cursor.getString(nameIdx) : "Unnamed Design",
                        dateIdx != -1 ? cursor.getString(dateIdx) : "Unknown Date"
                ));
            }
            cursor.close();
        }
        return designs;
    }

    public void deleteDesign(int designId, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Design")
                .setMessage("Are you sure you want to delete this design?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    int result = db.delete(DatabaseHelper.TABLE_DESIGNS, "design_id = ?", new String[]{String.valueOf(designId)});
                    if (result > 0) {
                        designList.remove(position);
                        adapter.notifyItemRemoved(position);
                        Toast.makeText(this, "Design deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void editDesign(Design design, int position) {
        EditText edtName = new EditText(this);
        edtName.setText(design.name);
        edtName.setPadding(50, 20, 50, 20);

        new AlertDialog.Builder(this)
                .setTitle("Edit Design Name")
                .setView(edtName)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = edtName.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        ContentValues values = new ContentValues();
                        values.put("design_name", newName);
                        
                        int result = db.update(DatabaseHelper.TABLE_DESIGNS, values, "design_id = ?", new String[]{String.valueOf(design.id)});
                        if (result > 0) {
                            design.name = newName;
                            adapter.notifyItemChanged(position);
                            Toast.makeText(this, "Design updated", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static class Design {
        int id;
        public String name;
        String date;

        public Design(int id, String name, String date) {
            this.id = id;
            this.name = name;
            this.date = date;
        }
    }

    static class DesignAdapter extends RecyclerView.Adapter<DesignAdapter.ViewHolder> {
        private final List<Design> designs;
        private final SavedDesignsActivity activity;

        DesignAdapter(SavedDesignsActivity activity, List<Design> designs) {
            this.activity = activity;
            this.designs = designs;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_design, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Design design = designs.get(position);
            holder.txtName.setText(design.name);
            holder.txtDate.setText("Saved on: " + design.date);
            
            holder.btnDelete.setOnClickListener(v -> activity.deleteDesign(design.id, position));
            holder.btnEdit.setOnClickListener(v -> activity.editDesign(design, position));
        }

        @Override
        public int getItemCount() {
            return designs.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtName, txtDate;
            ImageButton btnEdit, btnDelete;

            ViewHolder(View itemView) {
                super(itemView);
                txtName = itemView.findViewById(R.id.txtDesignName);
                txtDate = itemView.findViewById(R.id.txtDesignDate);
                btnEdit = itemView.findViewById(R.id.btnEditDesign);
                btnDelete = itemView.findViewById(R.id.btnDeleteDesign);
            }
        }
    }
}
