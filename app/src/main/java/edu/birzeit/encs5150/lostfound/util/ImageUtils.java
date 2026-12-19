package edu.birzeit.encs5150.lostfound.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

/** Copies a picked photo into the app's private folder (smaller copy) and loads thumbnails. */
public class ImageUtils {

    private static final int MAX_SIZE = 1024;

    private ImageUtils() {
    }

    /** Returns the path of the saved copy, or null if the photo could not be read. */
    public static String saveImage(Context context, Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            InputStream in = context.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, bounds);
            if (in != null) {
                in.close();
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, MAX_SIZE);
            in = context.getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, options);
            if (in != null) {
                in.close();
            }
            if (bitmap == null) {
                return null;
            }
            File dir = new File(context.getFilesDir(), "report_images");
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }
            File file = new File(dir, UUID.randomUUID().toString() + ".jpg");
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    /** Small bitmap for cards and the details screen, or null if the file is missing. */
    public static Bitmap loadThumbnail(String path, int maxSize) {
        if (path == null || !new File(path).exists()) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxSize);
        return BitmapFactory.decodeFile(path, options);
    }

    private static int sampleSize(int width, int height, int max) {
        int sample = 1;
        while (width / (sample * 2) >= max || height / (sample * 2) >= max) {
            sample *= 2;
        }
        return sample;
    }
}
