package com.example.foundit.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.databinding.ActivityPickLocationBinding;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.util.Locale;

public class PickLocationActivity extends AppCompatActivity {
    private ActivityPickLocationBinding binding;
    private Marker marker;
    private GeoPoint picked = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue("FoundItStudentApp/1.0 (fillio12)");

        binding = ActivityPickLocationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        binding.pickMap.setTileSource(TileSourceFactory.OpenTopo);
        binding.pickMap.setMultiTouchControls(true);

        // pochetna tochka: veke izbrana (pri izmena) ili Skopje
        double lat = getIntent().getDoubleExtra("lat", 0);
        double lng = getIntent().getDoubleExtra("lng", 0);
        if (lat != 0 || lng != 0) {
            GeoPoint start = new GeoPoint(lat, lng);
            binding.pickMap.getController().setZoom(16.0);
            binding.pickMap.getController().setCenter(start);
            setPoint(start);
        } else {
            binding.pickMap.getController().setZoom(13.0);
            binding.pickMap.getController().setCenter(new GeoPoint(41.9981, 21.4254));
        }

        // klik ili dolg klik na mapata = postavi marker
        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                setPoint(p);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                setPoint(p);
                return true;
            }
        };
        binding.pickMap.getOverlays().add(0, new MapEventsOverlay(receiver));

        binding.btnConfirm.setOnClickListener(v -> {
            if (picked == null) {
                Toast.makeText(this, "Prvo klikni na mapata", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent result = new Intent();
            result.putExtra("lat", picked.getLatitude());
            result.putExtra("lng", picked.getLongitude());
            setResult(RESULT_OK, result);
            finish();
        });
    }

    private void setPoint(GeoPoint p) {
        picked = p;
        if (marker == null) {
            marker = new Marker(binding.pickMap);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            d.setColor(Color.RED);
            d.setStroke(8, Color.WHITE);
            d.setSize(100, 100);
            marker.setIcon(d);
            binding.pickMap.getOverlays().add(marker);
        }
        marker.setPosition(p);
        binding.tvPicked.setText(String.format(Locale.US,
                "Izbrano: %.5f, %.5f", p.getLatitude(), p.getLongitude()));
        binding.pickMap.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.pickMap.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        binding.pickMap.onPause();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}