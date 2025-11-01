package com.sonyericsson.ui3d.core.mesh;

import com.sonyericsson.ui3d.core.math.Vector3f;

/* loaded from: classes.dex */
public class Plane extends Mesh {
    public static final int PRIMITIVE_COUNT = 6;
    private static final float[] TEXTURE_COORDS = {0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f, 0.0f};

    public Plane(float left, float top, float right, float bottom) {
        create(left, top, right, bottom);
    }

    public Plane(float width, float height) {
        create((-width) / 2.0f, height / 2.0f, width / 2.0f, (-height) / 2.0f);
    }

    public Plane(float width, float height, boolean cornerBoxInLeftCorner) {
        if (cornerBoxInLeftCorner) {
            createLeft((-width) / 2.0f, height / 2.0f, width / 2.0f, (-height) / 2.0f);
        } else {
            create((-width) / 2.0f, height / 2.0f, width / 2.0f, (-height) / 2.0f);
        }
    }

    private void create(float left, float top, float right, float bottom) {
        float[] vertices = {left, top, 0.0f, left, bottom, 0.0f, right, bottom, 0.0f, left, top, 0.0f, right, bottom, 0.0f, right, top, 0.0f};
        float[] normals = {0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f};
        setPrimitiveType(4);
        setVerticeData(vertices);
        setTextureCoords1Data(TEXTURE_COORDS);
        setNormalData(normals);
        setCount(6);
        setBoundingBox(new AABoundingBox(new Vector3f(left, bottom, 0.0f), new Vector3f(right, top, 0.0f)));
        setCornerBoundingBox(new AABoundingBox(new Vector3f(right / 2.0f, top / 2.0f, 0.0f), new Vector3f(right, top, 0.0f)));
    }

    private void createLeft(float left, float top, float right, float bottom) {
        create(left, top, right, bottom);
        setCornerBoundingBox(new AABoundingBox(new Vector3f(left, top / 2.0f, 0.0f), new Vector3f((right - (right / 2.0f)) + left, top, 0.0f)));
    }
}
