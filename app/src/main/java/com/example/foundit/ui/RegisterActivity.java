package com.example.foundit.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityRegisterBinding binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        DatabaseHelper db = new DatabaseHelper(this);

        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            String email = binding.etEmail.getText().toString().trim();
            String pass = binding.etPassword.getText().toString();
            if (name.isEmpty() || email.isEmpty() || pass.length() < 4) {
                Toast.makeText(this, "Popolnete gi polinjata (lozinka min 4 znaci)", Toast.LENGTH_SHORT).show();
            } else if (db.registerUser(name, email, pass)) {
                Toast.makeText(this, "Uspeshna registracija", Toast.LENGTH_SHORT).show();
                finish();   // se vrakja na Login
            } else {
                Toast.makeText(this, "Emailot veke postoi", Toast.LENGTH_SHORT).show();
            }
        });
    }
}