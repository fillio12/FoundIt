package com.example.foundit.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityRegisterBinding;
import com.example.foundit.util.Validators;

public class RegisterActivity extends AppCompatActivity {
    private static final int MIN_PASSWORD = 6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityRegisterBinding binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        DatabaseHelper db = new DatabaseHelper(this);

        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            String email = Validators.normalizeEmail(binding.etEmail.getText().toString());
            String phone = Validators.normalizePhone(binding.etPhone.getText().toString());
            String pass = binding.etPassword.getText().toString();
            String pass2 = binding.etPassword2.getText().toString();


            binding.etName.setError(null);
            binding.etEmail.setError(null);
            binding.etPhone.setError(null);
            binding.etPassword.setError(null);
            binding.etPassword2.setError(null);

            if (name.isEmpty()) {
                binding.etName.setError("Vnesete ime");
                return;
            }
            if (!Validators.isValidEmail(email)) {
                binding.etEmail.setError("Vnesete validen email (pr. ime@gmail.com)");
                return;
            }
            if (!Validators.isValidPhone(phone)) {
                binding.etPhone.setError("Vnesete validen broj (pr. 070123456)");
                return;
            }
            if (pass.length() < MIN_PASSWORD) {
                binding.etPassword.setError("Lozinkata mora da ima najmalku " + MIN_PASSWORD + " znaci");
                return;
            }
            if (!pass.equals(pass2)) {
                binding.etPassword2.setError("Lozinkite ne se sovpagaat");
                return;
            }
            if (db.emailExists(email)) {
                binding.etEmail.setError("Postoi korisnik so ovoj email");
                return;
            }

            if (db.registerUser(name, email, phone, pass)) {
                Toast.makeText(this, "Uspeshna registracija, najavete se", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Greshka pri registracija", Toast.LENGTH_SHORT).show();
            }
        });
    }
}