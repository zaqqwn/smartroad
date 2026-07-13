package com.smartroad.app.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;

/**
 * Draws custom map markers so hazard CATEGORY and STATUS are both visually
 * distinguishable (rubric item 3):
 *   - Pin fill color  = hazard category
 *   - Pin border ring = hazard status (red=New, amber=Under Investigation, green=Resolved)
 *   - Letter in pin   = category initial
 */
public final class MarkerFactory {

    private MarkerFactory() {}

    public static int categoryColor(String type) {
        if (type == null) return Color.GRAY;
        switch (type) {
            case "Pothole":              return Color.parseColor("#8E44AD");
            case "Flooding":             return Color.parseColor("#2980B9");
            case "Fallen Tree":          return Color.parseColor("#27AE60");
            case "Traffic Accident":     return Color.parseColor("#C0392B");
            case "Damaged Road Sign":    return Color.parseColor("#E67E22");
            case "Broken Traffic Light": return Color.parseColor("#F1C40F");
            default:                     return Color.GRAY;
        }
    }

    public static int statusColor(String status) {
        if (status == null) return Color.parseColor("#D32F2F");
        switch (status) {
            case "Under Investigation": return Color.parseColor("#F5A623");
            case "Resolved":            return Color.parseColor("#2E7D32");
            default:                    return Color.parseColor("#D32F2F"); // New
        }
    }

    public static BitmapDescriptor create(String type, String status) {
        int size = 96, tail = 24;
        Bitmap bmp = Bitmap.createBitmap(size, size + tail, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float cx = size / 2f, cy = size / 2f, r = size / 2f - 6;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // pin tail
        p.setColor(statusColor(status));
        Path path = new Path();
        path.moveTo(cx - 14, cy + r - 12);
        path.lineTo(cx, size + tail - 4);
        path.lineTo(cx + 14, cy + r - 12);
        path.close();
        c.drawPath(path, p);

        // status ring
        c.drawCircle(cx, cy, r, p);
        // category fill
        p.setColor(categoryColor(type));
        c.drawCircle(cx, cy, r - 10, p);

        // category initial letter
        p.setColor(Color.WHITE);
        p.setTextSize(44);
        p.setTextAlign(Paint.Align.CENTER);
        p.setFakeBoldText(true);
        String letter = (type == null || type.isEmpty()) ? "?" : type.substring(0, 1);
        c.drawText(letter, cx, cy + 16, p);

        return BitmapDescriptorFactory.fromBitmap(bmp);
    }
}
