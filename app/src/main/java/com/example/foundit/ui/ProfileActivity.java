package com.example.foundit.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import com.example.foundit.database.DatabaseHelper;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.databinding.ActivityProfileBinding;
public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityProfileBinding binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        String email = prefs.getString("email", "");
        DatabaseHelper db = new DatabaseHelper(this);

        binding.tvName.setText(db.getUserName(email));
        binding.tvEmail.setText("Email: " + email);
        binding.tvPhone.setText("Telefon: " + db.getUserPhone(email));

        binding.btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}