package com.sonyericsson.ui3d.core.texture;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class TextureFactory {
    private static final ArrayList<Texture> sTextures = new ArrayList<>();

    public static Texture createTextureFromeResource(Resources resources, int resource) {
        int[] textures = new int[1];
        UI3DUtil.glGenTexturesTraced(1, textures, 0);
        int mTextureID = textures[0];
        GLES20.glBindTexture(3553, mTextureID);
        GLES20.glTexParameterf(3553, 10241, 9729.0f);
        GLES20.glTexParameterf(3553, 10240, 9729.0f);
        GLES20.glTexParameteri(3553, 10242, 10497);
        GLES20.glTexParameteri(3553, 10243, 10497);
        Bitmap bitmap = BitmapFactory.decodeResource(resources, resource);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        Texture texture = new Texture(mTextureID);
        sTextures.add(texture);
        return texture;
    }

    public static Texture createTextureFromBitmap(Bitmap bitmap, boolean useMipMappedMinFilter) {
        int[] textures = new int[1];
        UI3DUtil.glGenTexturesTraced(1, textures, 0);
        int mTextureID = textures[0];
        GLES20.glBindTexture(3553, mTextureID);
        if (useMipMappedMinFilter) {
            GLES20.glTexParameterf(3553, 10241, 9987.0f);
        } else {
            GLES20.glTexParameterf(3553, 10241, 9729.0f);
        }
        GLES20.glTexParameterf(3553, 10240, 9729.0f);
        GLES20.glTexParameteri(3553, 10242, 10497);
        GLES20.glTexParameteri(3553, 10243, 10497);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        if (useMipMappedMinFilter) {
            GLES20.glGenerateMipmap(3553);
        }
        Texture texture = new Texture(mTextureID);
        sTextures.add(texture);
        return texture;
    }

    public static void deleteTexture(Texture texture) {
        int length = sTextures.size();
        for (int i = 0; i < length; i++) {
            if (texture == sTextures.get(i)) {
                sTextures.remove(i);
                texture.delete();
                return;
            }
        }
    }

    public static void destroy(GLSurfaceView glView, boolean hardDestroy) {
        if (hardDestroy) {
            sTextures.clear();
        } else if (glView != null) {
            glView.queueEvent(new Runnable() { // from class: com.sonyericsson.ui3d.core.texture.TextureFactory.1
                @Override // java.lang.Runnable
                public void run() {
                    Iterator<Texture> mIterator = TextureFactory.sTextures.iterator();
                    while (mIterator.hasNext()) {
                        Texture texture = mIterator.next();
                        if (texture != null) {
                            texture.delete();
                        }
                    }
                    TextureFactory.sTextures.clear();
                }
            });
        }
    }
}
