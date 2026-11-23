package com.example.foundit.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.databinding.ActivityAddItemBinding;

public class AddItemActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityAddItemBinding binding = ActivityAddItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);   // strelka nazad
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}