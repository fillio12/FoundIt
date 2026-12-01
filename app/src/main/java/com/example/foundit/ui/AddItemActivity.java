package com.example.foundit.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityAddItemBinding;
import com.example.foundit.model.Item;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.Calendar;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {
    private static final String[] CATEGORIES =
            {"Torbi", "Aksesoari", "Elektronika", "Dokumenti", "Kluchevi", "Drugo"};

    private ActivityAddItemBinding binding;
    private DatabaseHelper db;
    private FusedLocationProviderClient fused;
    private double lat = 0, lng = 0;
    private int editId = -1;          // -1 = nov predmet, inaku izmena
    private String photo = "";

    // Baranje dozvola za lokacija
    private final ActivityResultLauncher<String[]> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean granted =
                                Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                        || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                        if (granted) fetchLocation();
                        else Toast.makeText(this, "Dozvolata za lokacija e odbiena", Toast.LENGTH_SHORT).show();
                    });

    // Rezultat od izbor na lokacija na mapa
    private final ActivityResultLauncher<Intent> pickLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            lat = result.getData().getDoubleExtra("lat", 0);
                            lng = result.getData().getDoubleExtra("lng", 0);
                            showCoords();
                            if (binding.etLocation.getText().toString().trim().isEmpty()) {
                                binding.etLocation.setText(String.format(Locale.US, "%.5f, %.5f", lat, lng));
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db = new DatabaseHelper(this);
        fused = LocationServices.getFusedLocationProviderClient(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        binding.spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, CATEGORIES));

        binding.etDate.setOnClickListener(v -> showDatePicker());
        binding.btnLocation.setOnClickListener(v -> requestLocation());
        binding.btnSave.setOnClickListener(v -> save());

        binding.btnPickOnMap.setOnClickListener(v -> {
            Intent i = new Intent(this, PickLocationActivity.class);
            i.putExtra("lat", lat);
            i.putExtra("lng", lng);
            pickLauncher.launch(i);
        });

        editId = getIntent().getIntExtra("item_id", -1);
        if (editId != -1) loadForEdit();
    }

    private void loadForEdit() {
        Item item = db.getItemById(editId);
        if (item == null) { finish(); return; }
        getSupportActionBar().setTitle("Izmeni predmet");
        binding.etName.setText(item.getName());
        binding.etDescription.setText(item.getDescription());
        binding.etDate.setText(item.getDate());
        binding.etLocation.setText(item.getLocation());
        binding.rbFound.setChecked(item.getType().equals("FOUND"));
        binding.rbLost.setChecked(item.getType().equals("LOST"));
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(item.getCategory())) binding.spCategory.setSelection(i);
        }
        lat = item.getLatitude();
        lng = item.getLongitude();
        photo = item.getPhoto() == null ? "" : item.getPhoto();
        showCoords();
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                binding.etDate.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    // ---------- LOKACIJA ----------
    private void requestLocation() {
        permLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION});
    }

    @SuppressLint("MissingPermission")   // dozvolata e veke odobrena pred da stigneme tuka
    private void fetchLocation() {
        Toast.makeText(this, "Se bara lokacija...", Toast.LENGTH_SHORT).show();
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY,
                        new CancellationTokenSource().getToken())
                .addOnSuccessListener(loc -> {
                    if (loc == null) {
                        Toast.makeText(this, "Lokacijata ne e dostapna (vkluchi GPS)", Toast.LENGTH_LONG).show();
                        return;
                    }
                    lat = loc.getLatitude();
                    lng = loc.getLongitude();
                    showCoords();
                    if (binding.etLocation.getText().toString().trim().isEmpty()) {
                        binding.etLocation.setText(String.format(Locale.US, "%.5f, %.5f", lat, lng));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Greshka pri lokacija", Toast.LENGTH_SHORT).show());
    }

    private void showCoords() {
        binding.tvCoords.setText(lat == 0 && lng == 0
                ? "Koordinati: nepostaveni"
                : String.format(Locale.US, "Koordinati: %.5f, %.5f", lat, lng));
    }

    // ---------- ZACHUVAJ (CREATE / UPDATE) ----------
    private void save() {
        String name = binding.etName.getText().toString().trim();
        String desc = binding.etDescription.getText().toString().trim();
        String date = binding.etDate.getText().toString().trim();
        String loc = binding.etLocation.getText().toString().trim();
        String category = (String) binding.spCategory.getSelectedItem();
        String type = binding.rbFound.isChecked() ? "FOUND" : "LOST";

        if (name.isEmpty() || date.isEmpty() || loc.isEmpty()) {
            Toast.makeText(this, "Popolni ime, datum i lokacija", Toast.LENGTH_SHORT).show();
            return;
        }

        Item item = new Item(editId == -1 ? 0 : editId, name, desc, category, date,
                loc, lat, lng, type, photo);

        boolean ok = (editId == -1) ? db.insertItem(item) != -1 : db.updateItem(item);
        if (ok) {
            Toast.makeText(this, "Zachuvano", Toast.LENGTH_SHORT).show();
            finish();     // se vrakja; listata se osvezhuva vo onResume
        } else {
            Toast.makeText(this, "Greshka pri zachuvuvanje", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}