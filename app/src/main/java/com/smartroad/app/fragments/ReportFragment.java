package com.smartroad.app.fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartroad.app.R;
import com.smartroad.app.util.ImageUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Report hazard screen. The report AUTOMATICALLY includes:
 *   - current date & time (set at submission)
 *   - current GPS coordinates (FusedLocationProvider)
 *   - user-agent information (app version + Android version + device model)
 * and lets the user attach a photo (camera or gallery) as evidence.
 * Everything is automatically sent to the remote server (Firestore).
 */
public class ReportFragment extends Fragment {

    private static final String[] HAZARD_TYPES = {
            "Pothole", "Flooding", "Fallen Tree", "Traffic Accident",
            "Damaged Road Sign", "Broken Traffic Light"
    };

    private Spinner spType;
    private EditText etDescription;
    private ImageView ivPreview;
    private TextView tvAutoInfo;
    private Bitmap photoBitmap;
    private Double lat, lng;

    private ActivityResultLauncher<Void> cameraLauncher;
    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<String> cameraPermLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(), bmp -> {
                    if (bmp != null) setPhoto(bmp);
                });
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri == null) return;
                    try {
                        Bitmap bmp = MediaStore.Images.Media.getBitmap(
                                requireActivity().getContentResolver(), uri);
                        setPhoto(bmp);
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Could not load image", Toast.LENGTH_SHORT).show();
                    }
                });
        cameraPermLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {
                    if (granted) cameraLauncher.launch(null);
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_report, container, false);
        spType = v.findViewById(R.id.spType);
        etDescription = v.findViewById(R.id.etDescription);
        ivPreview = v.findViewById(R.id.ivPreview);
        tvAutoInfo = v.findViewById(R.id.tvAutoInfo);

        spType.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, HAZARD_TYPES));

        Button btnCamera = v.findViewById(R.id.btnCamera);
        Button btnGallery = v.findViewById(R.id.btnGallery);
        Button btnSubmit = v.findViewById(R.id.btnSubmit);

        btnCamera.setOnClickListener(x -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                cameraLauncher.launch(null);
            } else {
                cameraPermLauncher.launch(Manifest.permission.CAMERA);
            }
        });
        btnGallery.setOnClickListener(x -> galleryLauncher.launch("image/*"));
        btnSubmit.setOnClickListener(x -> submit());

        fetchLocation();
        return v;
    }

    private void setPhoto(Bitmap bmp) {
        photoBitmap = bmp;
        ivPreview.setImageBitmap(bmp);
        ivPreview.setVisibility(View.VISIBLE);
    }

    @SuppressLint("MissingPermission")
    private void fetchLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            return;
        }
        LocationServices.getFusedLocationProviderClient(requireActivity())
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, new CancellationTokenSource().getToken())
                .addOnSuccessListener(loc -> {
                    if (loc != null && isAdded()) {
                        lat = loc.getLatitude();
                        lng = loc.getLongitude();
                        updateAutoInfo();
                    }
                });
    }

    private void updateAutoInfo() {
        String now = new SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(new Date());
        tvAutoInfo.setText(String.format(Locale.US,
                "Auto-attached:\nDate/Time: %s\nGPS: %.6f, %.6f", now, lat, lng));
    }

    /** User-agent info required by the admin report list (rubric 6). */
    public static String buildUserAgent() {
        return "SmartRoad/1.0 (Android " + Build.VERSION.RELEASE + "; " + Build.MODEL + ")";
    }

    private void submit() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        if (lat == null || lng == null) {
            Toast.makeText(requireContext(), "Waiting for GPS fix… try again in a moment", Toast.LENGTH_SHORT).show();
            fetchLocation();
            return;
        }
        String description = etDescription.getText().toString().trim();
        if (description.isEmpty()) {
            Toast.makeText(requireContext(), "Please describe the hazard", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(user.getUid()).get().addOnSuccessListener(profile -> {
            Map<String, Object> report = new HashMap<>();
            report.put("type", spType.getSelectedItem().toString());
            report.put("description", description);
            report.put("status", "New");
            report.put("latitude", lat);
            report.put("longitude", lng);
            report.put("timestamp", System.currentTimeMillis());   // auto date & time
            report.put("userId", user.getUid());
            report.put("username", profile.getString("username"));
            report.put("realName", profile.getString("realName"));
            report.put("userAgent", buildUserAgent());             // auto user-agent
            report.put("photoBase64", photoBitmap != null ? ImageUtil.bitmapToBase64(photoBitmap) : "");

            db.collection("hazards").add(report)
                    .addOnSuccessListener(r -> {
                        Toast.makeText(requireContext(), "Hazard reported. Thank you!", Toast.LENGTH_LONG).show();
                        etDescription.setText("");
                        ivPreview.setImageBitmap(null);
                        ivPreview.setVisibility(View.GONE);
                        photoBitmap = null;
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(requireContext(), "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == 101 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchLocation();
        }
    }
}
