package com.example.foundit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityDetailsBinding;
import com.example.foundit.model.Item;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {
    private ActivityDetailsBinding binding;
    private DatabaseHelper db;
    private int itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db = new DatabaseHelper(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        itemId = getIntent().getIntExtra("item_id", -1);

        binding.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, AddItemActivity.class);
            i.putExtra("item_id", itemId);          // istata forma, vo rezim na izmena
            startActivity(i);
        });

        binding.btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Brishenje")
                        .setMessage("Dali sakate da go izbrishete predmetot?")
                        .setPositiveButton("Izbrishi", (d, w) -> {
                            if (db.deleteItem(itemId)) {
                                Toast.makeText(this, "Izbrishano", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        })
                        .setNegativeButton("Otkazhi", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItem();        // osvezhuva posle izmena
    }

    private void loadItem() {
        Item item = db.getItemById(itemId);
        if (item == null) { finish(); return; }

        binding.tvName.setText(item.getName());
        binding.tvDescription.setText(item.getDescription());
        binding.tvCategory.setText("Kategorija: " + item.getCategory());
        binding.tvDate.setText("Datum: " + item.getDate());
        String loc = "Lokacija: " + item.getLocation();
        if (item.getLatitude() != 0 || item.getLongitude() != 0) {
            loc += String.format(Locale.US, "\n(%.5f, %.5f)", item.getLatitude(), item.getLongitude());
        }
        binding.tvLocation.setText(loc);
        binding.tvType.setText(item.getType().equals("LOST") ? "Izgubeno" : "Pronajdeno");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}