package com.smartroad.app;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.smartroad.app.model.Hazard;
import com.smartroad.app.util.ImageUtil;
import com.smartroad.app.util.MarkerFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Hazard details screen: full report info + evidence photo. */
public class HazardDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hazard_details);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String hazardId = getIntent().getStringExtra("hazardId");
        if (hazardId == null) { finish(); return; }

        FirebaseFirestore.getInstance().collection("hazards").document(hazardId)
                .get().addOnSuccessListener(doc -> {
                    Hazard h = doc.toObject(Hazard.class);
                    if (h == null) return;

                    ((TextView) findViewById(R.id.tvType)).setText(h.getType());
                    TextView tvStatus = findViewById(R.id.tvStatus);
                    tvStatus.setText(h.getStatus());
                    tvStatus.setTextColor(MarkerFactory.statusColor(h.getStatus()));
                    ((TextView) findViewById(R.id.tvDescription)).setText(h.getDescription());
                    ((TextView) findViewById(R.id.tvReporter)).setText(
                            "Reported by " + h.getRealName() + " (@" + h.getUsername() + ")");
                    String when = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                            .format(new Date(h.getTimestamp()));
                    ((TextView) findViewById(R.id.tvWhen)).setText(when);
                    ((TextView) findViewById(R.id.tvCoords)).setText(
                            String.format(Locale.US, "GPS: %.6f, %.6f", h.getLatitude(), h.getLongitude()));

                    Bitmap photo = ImageUtil.base64ToBitmap(h.getPhotoBase64());
                    ImageView ivPhoto = findViewById(R.id.ivPhoto);
                    if (photo != null) ivPhoto.setImageBitmap(photo);
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
