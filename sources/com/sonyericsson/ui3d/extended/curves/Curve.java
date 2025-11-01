package com.sonyericsson.ui3d.extended.curves;

import android.util.Pair;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import java.util.LinkedList;
import java.util.List;

/* loaded from: classes.dex */
public abstract class Curve {
    public abstract void addBump(float f, float f2, Vector3f vector3f);

    public abstract void debugDump();

    public abstract void define(CurveInterpolator curveInterpolator, List<Vector3f> list, LinkedList<Pair<Float, Quaternion>> linkedList, Vector3f vector3f);

    public abstract void dumpToMethod(String str);

    public abstract float getBumpBeginT();

    public abstract float getBumpCenterT();

    public abstract float getBumpEndT();

    public abstract float getBumpFactor(float f);

    public abstract void getOrientation(float f, Quaternion quaternion);

    public abstract void getPosition(float f, Vector3f vector3f);

    public abstract Vector3f getPositionOfCurve();
}
