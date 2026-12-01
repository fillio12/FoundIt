package com.example.foundit.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.foundit.R;
import com.example.foundit.database.DatabaseHelper;
import com.example.foundit.model.Item;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.MapTileIndex;

import java.util.ArrayList;
import java.util.List;

public class MapFragment extends Fragment {
    private MapView mapView;
    private DatabaseHelper db;
    private boolean cameraMoved = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        Context ctx = requireContext().getApplicationContext();
        Configuration.getInstance().load(ctx,
                ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue("FoundItStudentApp/1.0 (fillio12)");
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new DatabaseHelper(requireContext());

        mapView = view.findViewById(R.id.mapView);
        mapView.setTileSource(TileSourceFactory.OpenTopo);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(12.0);
        mapView.getController().setCenter(new GeoPoint(41.9981, 21.4254));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
            loadMarkers();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mapView != null) mapView.onDetach();
        mapView = null;
    }

    private void loadMarkers() {
        mapView.getOverlays().clear();
        List<GeoPoint> points = new ArrayList<>();

        for (Item item : db.getItems(null)) {
            if (item.getLatitude() == 0 && item.getLongitude() == 0) continue; // nema koordinati

            GeoPoint pos = new GeoPoint(item.getLatitude(), item.getLongitude());
            boolean lost = "LOST".equals(item.getType());
            final int itemId = item.getId();

            Marker marker = new Marker(mapView);
            marker.setPosition(pos);
            marker.setTitle(item.getName());
            marker.setSnippet((lost ? "Izgubeno" : "Pronajdeno") + " - " + item.getLocation());
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            marker.setIcon(circle(lost ? Color.RED : Color.BLUE));


            marker.setOnMarkerClickListener((m, mv) -> {
                if (m.isInfoWindowShown()) {
                    Intent intent = new Intent(requireContext(), DetailsActivity.class);
                    intent.putExtra("item_id", itemId);
                    startActivity(intent);
                } else {
                    InfoWindow.closeAllInfoWindowsOn(mv);
                    m.showInfoWindow();
                }
                return true;
            });

            mapView.getOverlays().add(marker);
            points.add(pos);
        }

        if (!cameraMoved && !points.isEmpty()) {
            cameraMoved = true;
            if (points.size() == 1) {
                mapView.getController().setZoom(15.0);
                mapView.getController().setCenter(points.get(0));
            } else {
                final BoundingBox box = BoundingBox.fromGeoPoints(points);
                mapView.post(() -> mapView.zoomToBoundingBox(box, true, 120));
            }
        }
        mapView.invalidate();
    }


    private GradientDrawable circle(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setStroke(8, Color.WHITE);
        d.setSize(100, 100);
        return d;
    }

    private static final OnlineTileSourceBase CARTO = new OnlineTileSourceBase(
            "CartoVoyager", 0, 19, 256, ".png",
            new String[]{
                    "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
                    "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
                    "https://c.basemaps.cartocdn.com/rastertiles/voyager/"}) {
        @Override
        public String getTileURLString(long pMapTileIndex) {
            return getBaseUrl()
                    + MapTileIndex.getZoom(pMapTileIndex) + "/"
                    + MapTileIndex.getX(pMapTileIndex) + "/"
                    + MapTileIndex.getY(pMapTileIndex)
                    + mImageFilenameEnding;
        }
    };
}