package com.sonyericsson.timescape.ui.adapter.utilities;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.ui3d.core.math.MathExt;
import java.io.IOException;
import java.lang.ref.SoftReference;
import java.util.HashMap;

/* loaded from: classes.dex */
public class IconHandler {
    private static final String LOG_TAG = "Timescape UI: IconHandler";
    private static int sBitmapResizeSize;
    protected static final HashMap<Uri, SoftReference<Bitmap>> mIconMap = new HashMap<>();
    private static ImageDecoder sImageDecoder = new ImageDecoder();

    private static Bitmap loadIcon(Context context, Uri iconUri) throws IOException {
        if (context == null) {
            throw new IllegalArgumentException("context cannot be null");
        }
        Bitmap icon = sImageDecoder.decodeImageFromUri(context, iconUri, Bitmap.Config.ARGB_8888);
        Bitmap resized = null;
        if (icon != null) {
            if (sBitmapResizeSize <= 0) {
                sBitmapResizeSize = context.getResources().getInteger(R.integer.icon_handler_resized_bitmap_size);
            }
            resized = resizeBitmap(icon, sBitmapResizeSize, sBitmapResizeSize);
            if (resized != null) {
                mIconMap.put(iconUri, new SoftReference<>(resized));
            }
        }
        return resized;
    }

    public static Bitmap getIcon(Context context, Uri iconUri) throws IOException {
        if (context == null) {
            throw new IllegalArgumentException("context cannot be null");
        }
        if (iconUri == null) {
            return null;
        }
        SoftReference<Bitmap> softRefIcon = mIconMap.get(iconUri);
        if (softRefIcon == null || softRefIcon.get() == null) {
            Bitmap icon = loadIcon(context, iconUri);
            return icon;
        }
        Bitmap icon2 = softRefIcon.get();
        return icon2;
    }

    public static Bitmap getDefaultIcon(Context context) {
        Bitmap defaultSourceIconBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.default_source_icon);
        if (defaultSourceIconBitmap == null) {
        }
        return defaultSourceIconBitmap;
    }

    private static Bitmap resizeBitmap(Bitmap bitmap, int newWidth, int newHeight) {
        Bitmap temp;
        if (bitmap == null) {
            return null;
        }
        float scaleRatioWidth = newWidth / bitmap.getWidth();
        float scaleRatioHeight = newHeight / bitmap.getHeight();
        if (scaleRatioWidth >= scaleRatioHeight) {
            scaleRatioHeight = scaleRatioWidth;
        }
        float scaleRatio = scaleRatioHeight * 0.5f;
        if (scaleRatio > 1.0f) {
            temp = Bitmap.createScaledBitmap(bitmap, (int) (bitmap.getWidth() * scaleRatio), (int) (bitmap.getHeight() * scaleRatio), true);
        } else {
            temp = bitmap;
        }
        int sourceWidth = temp.getWidth();
        int sourceHeight = temp.getHeight();
        Bitmap destBitmap = Bitmap.createBitmap(newWidth, newHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(destBitmap);
        Rect src = new Rect(0, 0, sourceWidth, sourceHeight);
        Rect dst = MathExt.scaleToMinimumAndKeepAspectRatio(src, new Rect(0, 0, newWidth, newHeight));
        dst.offset(newWidth - dst.width(), 0);
        canvas.drawBitmap(temp, src, dst, new Paint());
        temp.recycle();
        return destBitmap;
    }

    public static void clear() {
        if (mIconMap != null) {
            mIconMap.clear();
        }
        sImageDecoder.reset();
    }
}
