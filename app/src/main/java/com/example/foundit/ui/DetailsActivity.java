package com.example.foundit.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.databinding.ActivityDetailsBinding;
import com.example.foundit.model.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {
    private ActivityDetailsBinding binding;
    private DatabaseHelper db;
    private int itemId;
    private String currentEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db = new DatabaseHelper(this);

        currentEmail = getSharedPreferences("session", MODE_PRIVATE).getString("email", "");

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        itemId = getIntent().getIntExtra("item_id", -1);

        binding.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, AddItemActivity.class);
            i.putExtra("item_id", itemId);
            startActivity(i);
        });

        binding.btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Brishenje")
                        .setMessage("Dali sakate da go izbrishete predmetot?")
                        .setPositiveButton("Izbrishi", (d, w) -> {
                            if (db.deleteItem(itemId, currentEmail)) {
                                Toast.makeText(this, "Izbrishano", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(this, "Nemate pravo da go izbrishete", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Otkazhi", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItem();
    }

    private void loadItem() {
        Item item = db.getItemById(itemId);
        if (item == null) {
            finish();
            return;
        }

        if (item.getPhoto().isEmpty()) {
            binding.ivPhoto.setVisibility(View.GONE);
        } else {
            binding.ivPhoto.setVisibility(View.VISIBLE);
            ImageUtil.load(binding.ivPhoto, item.getPhoto(), 800);
        }

        binding.tvName.setText(item.getName());
        binding.tvDescription.setText(item.getDescription());
        binding.tvCategory.setText("Kategorija: " + item.getCategory());
        binding.tvDate.setText("Datum: " + item.getDate());

        String loc = "Lokacija: " + item.getLocation();
        if (item.getLatitude() != 0 || item.getLongitude() != 0) {
            loc += String.format(Locale.US, "\n(%.5f, %.5f)", item.getLatitude(), item.getLongitude());
        }
        binding.tvLocation.setText(loc);


        binding.tvType.setText(item.getStatusLabel());
        binding.tvType.setTextColor(item.isReturned() ? 0xFF2E7D32 : 0xFFC62828);

        final String owner = item.getOwnerEmail();
        if (owner.isEmpty()) {
            binding.tvOwner.setVisibility(View.GONE);
        } else {
            String ownerName = db.getUserName(owner);
            binding.tvOwner.setVisibility(View.VISIBLE);
            binding.tvOwner.setText("Objavil: " + (ownerName.isEmpty() ? owner : ownerName + " (" + owner + ")"));
        }

        boolean isOwner = !owner.isEmpty() && owner.equalsIgnoreCase(currentEmail);
        int ownerVis = isOwner ? View.VISIBLE : View.GONE;
        binding.btnEdit.setVisibility(ownerVis);
        binding.btnDelete.setVisibility(ownerVis);
        binding.btnReturned.setVisibility(ownerVis);
        binding.btnReturned.setText(item.isReturned() ? "Vrati vo izgubeni" : "Oznachi kako pronajdeno");
        binding.btnReturned.setOnClickListener(v -> toggleFound(item));

        String phone = item.getContact();
        if (phone.isEmpty() && !owner.isEmpty()) phone = db.getUserPhone(owner);
        final String contactPhone = phone;

        if (contactPhone.isEmpty() && owner.isEmpty()) {
            binding.tvContact.setVisibility(View.GONE);
            binding.btnContact.setVisibility(View.GONE);
        } else {
            binding.tvContact.setVisibility(View.VISIBLE);
            binding.tvContact.setText("Kontakt: " + (contactPhone.isEmpty() ? owner : contactPhone));
            boolean showBtn = !isOwner;
            binding.btnContact.setVisibility(showBtn ? View.VISIBLE : View.GONE);
            final String itemName = item.getName();
            binding.btnContact.setOnClickListener(v -> contactOwner(contactPhone, owner, itemName));
        }
    }

    private void toggleFound(Item item) {
        String newStatus = item.isReturned() ? Item.STATUS_ACTIVE : Item.STATUS_RETURNED;
        if (db.setStatus(item.getId(), currentEmail, newStatus)) {
            Toast.makeText(this,
                    item.isReturned() ? "Predmetot e povtorno vo izgubeni" : "Oznacheno kako pronajdeno",
                    Toast.LENGTH_SHORT).show();
            loadItem();
        } else {
            Toast.makeText(this, "Nemate pravo da go menuvate statusot", Toast.LENGTH_SHORT).show();
        }
    }

    private void contactOwner(String phone, String email, String itemName) {
        final String message = "Zdravo, pishuvam za predmetot \"" + itemName + "\" od Found It.";
        List<String> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();

        if (!phone.isEmpty()) {
            labels.add("Povikaj");
            actions.add(() -> open(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone))));

            labels.add("Isprati SMS");
            actions.add(() -> {
                Intent sms = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone));
                sms.putExtra("sms_body", message);
                open(sms);
            });

            labels.add("WhatsApp");
            actions.add(() -> {
                String intl = toInternational(phone);
                open(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/" + intl + "?text=" + Uri.encode(message))));
            });
        }
        if (!email.isEmpty()) {
            labels.add("Isprati email");
            actions.add(() -> {
                Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email));
                i.putExtra(Intent.EXTRA_SUBJECT, "Found It: " + itemName);
                i.putExtra(Intent.EXTRA_TEXT, message);
                open(i);
            });
        }

        new AlertDialog.Builder(this)
                .setTitle("Kontaktiraj")
                .setItems(labels.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .show();
    }

    private String toInternational(String phone) {
        if (phone.startsWith("+")) return phone.substring(1);
        if (phone.startsWith("00")) return phone.substring(2);
        if (phone.startsWith("0")) return "389" + phone.substring(1);
        return phone;
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Nema aplikacija za ovaa akcija na uredot", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
