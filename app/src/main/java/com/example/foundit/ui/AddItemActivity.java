package com.example.foundit.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityAddItemBinding;
import com.example.foundit.model.Item;
import com.example.foundit.util.Validators;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.Calendar;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {
    private static final String[] CATEGORIES =
            { "Aksesoari", "Elektronika", "Dokumenti", "Drugo"};

    private ActivityAddItemBinding binding;
    private DatabaseHelper db;
    private FusedLocationProviderClient fused;
    private double lat = 0, lng = 0;
    private int editId = -1;
    private String photo = "";
    private String currentEmail = "";
    private String ownerEmail = "";

    private final ActivityResultLauncher<String[]> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean granted =
                                Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                        || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                        if (granted) fetchLocation();
                        else Toast.makeText(this, "Dozvolata za lokacija e odbiena", Toast.LENGTH_SHORT).show();
                    });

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

    private final ActivityResultLauncher<PickVisualMediaRequest> photoLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    String path = ImageUtil.saveFromUri(this, uri);
                    if (path.isEmpty()) {
                        Toast.makeText(this, "Slikata ne mozhe da se vchita", Toast.LENGTH_SHORT).show();
                    } else {
                        photo = path;
                        showPhoto();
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
        currentEmail = getSharedPreferences("session", MODE_PRIVATE).getString("email", "");

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        binding.spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, CATEGORIES));

        binding.etDate.setOnClickListener(v -> showDatePicker());
        binding.btnLocation.setOnClickListener(v -> requestLocation());
        binding.btnSave.setOnClickListener(v -> save());

        binding.btnPhoto.setOnClickListener(v -> photoLauncher.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        binding.btnPickOnMap.setOnClickListener(v -> {
            Intent i = new Intent(this, PickLocationActivity.class);
            i.putExtra("lat", lat);
            i.putExtra("lng", lng);
            pickLauncher.launch(i);
        });

        if (currentEmail.isEmpty()) {
            Toast.makeText(this, "Najavete se za da objavite predmet", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        editId = getIntent().getIntExtra("item_id", -1);
        if (editId != -1) {
            loadForEdit();
        } else {
            binding.etContact.setText(db.getUserPhone(currentEmail));
        }
    }

    private void showPhoto() {
        if (photo.isEmpty()) {
            binding.ivPreview.setVisibility(View.GONE);
            binding.btnPhoto.setText("Dodadi slika");
        } else {
            binding.ivPreview.setVisibility(View.VISIBLE);
            ImageUtil.load(binding.ivPreview, photo, 600);
            binding.btnPhoto.setText("Smeni slika");
        }
    }

    private void loadForEdit() {
        Item item = db.getItemById(editId);
        if (item == null) {
            finish();
            return;
        }

        if (currentEmail.isEmpty() || !item.getOwnerEmail().equalsIgnoreCase(currentEmail)) {
            Toast.makeText(this, "Mozhete da menuvate samo svoi predmeti", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        ownerEmail = item.getOwnerEmail();
        // statusot se prikazhuva vo izborot Izgubeno / Pronajdeno
        binding.rbFound.setChecked(item.isReturned());
        binding.rbLost.setChecked(!item.isReturned());

        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Izmeni oglas");
        binding.etName.setText(item.getName());
        binding.etDescription.setText(item.getDescription());
        binding.etDate.setText(item.getDate());
        binding.etLocation.setText(item.getLocation());
        binding.etContact.setText(item.getContact());
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(item.getCategory())) binding.spCategory.setSelection(i);
        }
        lat = item.getLatitude();
        lng = item.getLongitude();
        photo = item.getPhoto();
        showCoords();
        showPhoto();
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                binding.etDate.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void requestLocation() {
        permLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION});
    }

    @SuppressLint("MissingPermission")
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

    private void save() {
        String name = binding.etName.getText().toString().trim();
        String desc = binding.etDescription.getText().toString().trim();
        String date = binding.etDate.getText().toString().trim();
        String loc = binding.etLocation.getText().toString().trim();
        String contact = Validators.normalizePhone(binding.etContact.getText().toString());
        String category = (String) binding.spCategory.getSelectedItem();
        // statusot go bira korisnikot: Izgubeno (ACTIVE) ili Pronajdeno (RETURNED)
        String status = binding.rbFound.isChecked() ? Item.STATUS_RETURNED : Item.STATUS_ACTIVE;

        if (name.isEmpty() || date.isEmpty() || loc.isEmpty()) {
            Toast.makeText(this, "Popolni ime, datum i lokacija", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Validators.isValidPhone(contact)) {
            binding.etContact.setError("Vnesete validen telefonski broj (pr. 070123456)");
            return;
        }

        String owner = (editId == -1) ? currentEmail : ownerEmail;

        Item item = new Item(editId == -1 ? 0 : editId, name, desc, category, date,
                loc, lat, lng, photo, owner, contact, status);

        boolean ok = (editId == -1)
                ? db.insertItem(item) != -1
                : db.updateItem(item, currentEmail);

        if (ok) {
            Toast.makeText(this, "Zachuvano", Toast.LENGTH_SHORT).show();
            finish();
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