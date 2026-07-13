package com.smartroad.app.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import java.io.ByteArrayOutputStream;

/**
 * Photos are stored as compressed Base64 JPEG strings inside Firestore documents
 * (keeps the project on the free Firebase Spark plan - no Cloud Storage needed).
 * Images are downscaled to max 800px and compressed to stay well under the 1MB
 * Firestore document limit.
 */
public final class ImageUtil {
    private static final int MAX_DIM = 800;
    private static final int JPEG_QUALITY = 60;

    private ImageUtil() {}

    public static String bitmapToBase64(Bitmap bitmap) {
        Bitmap scaled = scaleDown(bitmap);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    public static Bitmap base64ToBitmap(String base64) {
        if (base64 == null || base64.isEmpty()) return null;
        byte[] bytes = Base64.decode(base64, Base64.NO_WRAP);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    private static Bitmap scaleDown(Bitmap src) {
        int w = src.getWidth(), h = src.getHeight();
        if (w <= MAX_DIM && h <= MAX_DIM) return src;
        float ratio = Math.min((float) MAX_DIM / w, (float) MAX_DIM / h);
        return Bitmap.createScaledBitmap(src, Math.round(w * ratio), Math.round(h * ratio), true);
    }
}
