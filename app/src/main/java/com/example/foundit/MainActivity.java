package com.example.foundit;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;

import com.example.foundit.databinding.ActivityMainBinding;
import com.example.foundit.databinding.DialogFilterBinding;
import com.example.foundit.model.FilterState;
import com.example.foundit.ui.AddItemActivity;
import com.example.foundit.ui.BaseItemsFragment;
import com.example.foundit.ui.FoundItemsFragment;
import com.example.foundit.ui.HomeFragment;
import com.example.foundit.ui.LoginActivity;
import com.example.foundit.ui.LostItemsFragment;
import com.example.foundit.ui.MapFragment;
import com.example.foundit.ui.ProfileActivity;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String[] CATEGORIES =
            {"Site", "Aksesoari", "Elektronika", "Dokumenti", "Drugo"};

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSharedPreferences("session", MODE_PRIVATE).getString("email", null) == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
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

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Ime, opis ili lokacija");
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String q) {
                FilterState.query = q == null ? "" : q.trim();
                refreshCurrent();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String q) {
                FilterState.query = q == null ? "" : q.trim();
                refreshCurrent();
                return true;
            }
        });
        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                FilterState.query = "";
                refreshCurrent();
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.action_filter) {
            showFilterDialog();
        }
        return true;
    }

    private void showFilterDialog() {
        DialogFilterBinding b = DialogFilterBinding.inflate(getLayoutInflater());

        b.spFilterCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, CATEGORIES));
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(FilterState.category)) b.spFilterCategory.setSelection(i);
        }
        b.etFilterLocation.setText(FilterState.location);
        b.etDateFrom.setText(FilterState.dateFrom);
        b.etDateTo.setText(FilterState.dateTo);

        b.etDateFrom.setOnClickListener(v -> pickDate(b.etDateFrom));
        b.etDateTo.setOnClickListener(v -> pickDate(b.etDateTo));

        new AlertDialog.Builder(this)
                .setTitle("Filtriranje")
                .setView(b.getRoot())
                .setPositiveButton("Primeni", (d, w) -> {
                    String cat = (String) b.spFilterCategory.getSelectedItem();
                    FilterState.category = "Site".equals(cat) ? "" : cat;
                    FilterState.location = b.etFilterLocation.getText().toString().trim();
                    FilterState.dateFrom = b.etDateFrom.getText().toString().trim();
                    FilterState.dateTo = b.etDateTo.getText().toString().trim();
                    refreshCurrent();
                })
                .setNeutralButton("Izbrishi filter", (d, w) -> {
                    FilterState.clearFilters();
                    refreshCurrent();
                })
                .setNegativeButton("Otkazhi", null)
                .show();
    }

    private void pickDate(EditText target) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                target.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void refreshCurrent() {
        Fragment f = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (f instanceof BaseItemsFragment) ((BaseItemsFragment) f).refresh();
        binding.toolbar.setSubtitle(FilterState.isActive() ? "Aktiven filter" : null);
    }
}