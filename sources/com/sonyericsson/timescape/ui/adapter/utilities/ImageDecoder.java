package com.sonyericsson.timescape.ui.adapter.utilities;

import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.ContactsContract;
import android.util.Log;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
public class ImageDecoder {
    private static final long DEFAULT_INVALID_URI_DURATION = 14400000;
    private static final String HTTPS_SCHEME = "https";
    private static final String HTTP_SCHEME = "http";
    private long mInvalidUriDuration = DEFAULT_INVALID_URI_DURATION;
    private Map<Uri, Long> mBadUris = Collections.synchronizedMap(new HashMap());

    public void setInvalidUriDuration(long duration) {
        this.mInvalidUriDuration = duration;
    }

    public Bitmap decodeImageFromUri(Context context, Uri imageUri, Bitmap.Config bitmapConfig) throws IOException {
        Bitmap imageBitmap = null;
        String imageScheme = imageUri.getScheme();
        InputStream inputStream = null;
        try {
            if (isBadUri(imageUri)) {
                return null;
            }
            try {
                try {
                    try {
                        if ("content".equals(imageScheme) || "file".equals(imageScheme) || "android.resource".equals(imageScheme)) {
                            inputStream = context.getContentResolver().openInputStream(imageUri);
                        } else if (HTTP_SCHEME.equals(imageScheme) || HTTPS_SCHEME.equals(imageScheme)) {
                            Uri cachedImageUri = new Uri.Builder().scheme("content").authority(EventStreamContentProvider.Uris.AUTHORITY_IMAGES).appendEncodedPath(EventStreamContentProvider.Uris.ONLINE_IMAGE_CACHE_PATH).appendQueryParameter(EventStreamContentProvider.Uris.ONLINE_IMAGE_URI_QUERY_PARAM, imageUri.toString()).build();
                            inputStream = context.getContentResolver().openInputStream(cachedImageUri);
                        }
                        if (inputStream != null) {
                            try {
                                BitmapFactory.Options options = new BitmapFactory.Options();
                                options.inPreferredConfig = bitmapConfig;
                                imageBitmap = BitmapFactory.decodeStream(inputStream, null, options);
                            } catch (OutOfMemoryError e) {
                                imageBitmap = null;
                            }
                        }
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (IOException e2) {
                                Log.e(UI3DUtil.LOG_TAG, "Failed to access image file");
                            }
                        }
                    } catch (SQLiteException e3) {
                        Log.e(UI3DUtil.LOG_TAG, "Database failure during loading, decoding or caching image");
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (IOException e4) {
                                Log.e(UI3DUtil.LOG_TAG, "Failed to access image file");
                            }
                        }
                    }
                } catch (IllegalArgumentException e5) {
                    Log.e(UI3DUtil.LOG_TAG, "Failed loading, decoding or caching image");
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (IOException e6) {
                            Log.e(UI3DUtil.LOG_TAG, "Failed to access image file");
                        }
                    }
                }
            } catch (FileNotFoundException e7) {
                Log.e(UI3DUtil.LOG_TAG, "Failed loading, decoding or caching image");
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e8) {
                        Log.e(UI3DUtil.LOG_TAG, "Failed to access image file");
                    }
                }
            } catch (Exception e9) {
                Log.e(UI3DUtil.LOG_TAG, "Failed loading, decoding or caching image " + e9.getMessage());
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e10) {
                        Log.e(UI3DUtil.LOG_TAG, "Failed to access image file");
                    }
                }
            }
            if (imageBitmap == null) {
                addBadUri(imageUri);
            }
            return imageBitmap;
        } catch (Throwable th) {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e11) {
                    Log.e(UI3DUtil.LOG_TAG, "Failed to access image file");
                }
            }
            throw th;
        }
    }

    public Bitmap decodeContactImageFromUri(Context context, Uri contactUri, Bitmap.Config bitmapConfig, ContactsDBUtilities dbUtilities) throws IOException {
        Bitmap bitmap = null;
        if (isBadUri(contactUri)) {
            return null;
        }
        if (contactUri != null && !ContactsContract.Contacts.CONTENT_URI.equals(contactUri)) {
            InputStream inputStream = null;
            try {
                inputStream = dbUtilities.getPhotoFromContacts(context.getContentResolver(), contactUri);
                if (inputStream != null) {
                    try {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inPreferredConfig = bitmapConfig;
                        bitmap = BitmapFactory.decodeStream(inputStream, null, options);
                    } catch (OutOfMemoryError e) {
                        Log.e(UI3DUtil.LOG_TAG, "Failed to decode bitmap", e);
                        bitmap = null;
                    }
                }
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e2) {
                        Log.e(UI3DUtil.LOG_TAG, "Failed to access image file");
                    }
                }
            }
        }
        if (bitmap == null) {
            addBadUri(contactUri);
        }
        return bitmap;
    }

    public void reset() {
        this.mBadUris.clear();
    }

    void addBadUri(Uri uri) {
        Long timeStamp = this.mBadUris.get(uri);
        if (timeStamp == null) {
            this.mBadUris.put(uri, Long.valueOf(System.currentTimeMillis()));
        }
    }

    boolean isBadUri(Uri uri) {
        boolean badUri = false;
        Long timeStamp = this.mBadUris.get(uri);
        if (timeStamp != null) {
            long deltaTime = System.currentTimeMillis() - timeStamp.longValue();
            badUri = deltaTime < this.mInvalidUriDuration;
            if (!badUri) {
                this.mBadUris.remove(uri);
            }
        }
        return badUri;
    }
}
