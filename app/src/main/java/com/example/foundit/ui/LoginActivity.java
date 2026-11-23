package com.example.foundit.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.MainActivity;
import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        if (prefs.getString("email", null) != null) {   // veke najaven
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        DatabaseHelper db = new DatabaseHelper(this);

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String pass = binding.etPassword.getText().toString();
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Popolnete gi polinjata", Toast.LENGTH_SHORT).show();
            } else if (db.checkUser(email, pass)) {
                prefs.edit().putString("email", email).apply();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Pogreshen email ili lozinka", Toast.LENGTH_SHORT).show();
            }
        });

        binding.tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}