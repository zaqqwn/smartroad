package com.smartroad.app.fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartroad.app.HazardDetailsActivity;
import com.smartroad.app.R;
import com.smartroad.app.model.Hazard;
import com.smartroad.app.util.MarkerFactory;

/**
 * Rubric 2 + 3: Google Map with real-time GPS location (blue dot follows the
 * user via FusedLocationProvider updates) and hazard markers downloaded live
 * from the remote server (Firestore snapshot listener). Marker color =
 * category, ring color = status. Tapping a marker's info window opens the
 * hazard details screen.
 */
public class MapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap map;
    private FusedLocationProviderClient locationClient;
    private LocationCallback locationCallback;
    private boolean cameraCentered = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_map, container, false);
        locationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        SupportMapFragment mapFragment = (SupportMapFragment)
                getChildFragmentManager().findFragmentById(R.id.mapContainer);
        if (mapFragment != null) mapFragment.getMapAsync(this);
        return v;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.getUiSettings().setZoomControlsEnabled(true);
        enableMyLocation();
        loadHazards();

        map.setOnInfoWindowClickListener(marker -> {
            String hazardId = (String) marker.getTag();
            if (hazardId != null) {
                Intent i = new Intent(requireContext(), HazardDetailsActivity.class);
                i.putExtra("hazardId", hazardId);
                startActivity(i);
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }
        map.setMyLocationEnabled(true);

        LocationRequest request = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 5000).build();
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                if (result.getLastLocation() != null && map != null && !cameraCentered) {
                    LatLng me = new LatLng(result.getLastLocation().getLatitude(),
                            result.getLastLocation().getLongitude());
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(me, 15f));
                    cameraCentered = true;
                }
            }
        };
        locationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper());
    }

    /** Live download of hazards from the remote server (Firestore). */
    private void loadHazards() {
        FirebaseFirestore.getInstance().collection("hazards")
                .addSnapshotListener((snap, e) -> {
                    if (e != null || snap == null || map == null || !isAdded()) return;
                    map.clear();
                    snap.forEach(doc -> {
                        Hazard h = doc.toObject(Hazard.class);
                        Marker m = map.addMarker(new MarkerOptions()
                                .position(new LatLng(h.getLatitude(), h.getLongitude()))
                                .title(h.getType() + " [" + h.getStatus() + "]")
                                .snippet("Tap for details")
                                .icon(MarkerFactory.create(h.getType(), h.getStatus())));
                        if (m != null) m.setTag(doc.getId());
                    });
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == 100 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            Toast.makeText(requireContext(),
                    "Location permission is required to show your position", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationCallback != null) locationClient.removeLocationUpdates(locationCallback);
    }
}
