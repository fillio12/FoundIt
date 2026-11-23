package com.example.foundit.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityDetailsBinding;
import com.example.foundit.model.Item;

public class DetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityDetailsBinding binding = ActivityDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);   // strelka nazad
        }

        int id = getIntent().getIntExtra("item_id", -1);   // go zemame ID od Intent
        Item item = new DatabaseHelper(this).getItemById(id);
        if (item == null) {   // ako predmetot ne postoi, zatvori go ekranot
            finish();
            return;
        }

        binding.tvName.setText(item.getName());
        binding.tvDescription.setText(item.getDescription());
        binding.tvCategory.setText("Kategorija: " + item.getCategory());
        binding.tvDate.setText("Datum: " + item.getDate());
        binding.tvLocation.setText("Lokacija: " + item.getLocation());
        binding.tvType.setText(item.getType().equals("LOST") ? "Izgubeno" : "Pronajdeno");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();   // strelkata nazad go zatvora ekranot
        return true;
    }
}