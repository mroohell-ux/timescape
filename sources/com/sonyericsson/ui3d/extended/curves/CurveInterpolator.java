package com.sonyericsson.ui3d.extended.curves;

import com.sonyericsson.ui3d.core.math.Vector3f;
import java.util.List;

/* loaded from: classes.dex */
public interface CurveInterpolator {
    boolean getInterpolationPoint(float f, Vector3f vector3f);

    boolean setCurve(List<Vector3f> list);
}
