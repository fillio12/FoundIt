package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.foundit.databinding.ActivityMainBinding;
import com.example.foundit.ui.AddItemActivity;
import com.example.foundit.ui.FoundItemsFragment;
import com.example.foundit.ui.HomeFragment;
import com.example.foundit.ui.LostItemsFragment;
import com.example.foundit.ui.MapFragment;
import com.example.foundit.ui.ProfileActivity;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f;
            if (id == R.id.nav_lost) f = new LostItemsFragment();
            else if (id == R.id.nav_found) f = new FoundItemsFragment();
            else if (id == R.id.nav_map) f = new MapFragment();
            else f = new HomeFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, f).commit();
            return true;
        });
        if (savedInstanceState == null) binding.bottomNav.setSelectedItemId(R.id.nav_home);

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddItemActivity.class)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else {
            Toast.makeText(this, "Ke se implementira podocna", Toast.LENGTH_SHORT).show();
        }
        return true;
    }
}