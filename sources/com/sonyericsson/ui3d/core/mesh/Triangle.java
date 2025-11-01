package com.sonyericsson.ui3d.core.mesh;

/* loaded from: classes.dex */
public class Triangle extends Mesh {
    public Triangle() {
        float[] triangleVerticesData = {-1.0f, -0.5f, 0.0f, 1.0f, -0.5f, 0.0f, 0.0f, 1.118034f, 0.0f};
        setVerticeData(triangleVerticesData);
        float[] triangleTextCoordData = {-0.5f, 0.0f, 1.5f, -0.0f, 0.5f, 1.618034f};
        setTextureCoords1Data(triangleTextCoordData);
    }
}
