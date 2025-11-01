package com.sonyericsson.ui3d.extended.math;

import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.extended.curves.CachedCurve;
import com.sonyericsson.ui3d.extended.curves.CatmullRomInterpolator;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class CatmullRomTrapezFunction implements TrapezFunction {
    private CachedCurve cm;
    private Vector3f mTmpPosition;

    public CatmullRomTrapezFunction(LinkedList<Vector3f> alphaEntries) {
        this.cm = new CachedCurve();
        this.mTmpPosition = new Vector3f();
        CatmullRomInterpolator interpolator = new CatmullRomInterpolator();
        this.cm.define(interpolator, alphaEntries, new LinkedList<>(), new Vector3f(0.0f, 0.0f, 0.0f));
    }

    public CatmullRomTrapezFunction(CachedCurve cC) {
        this.cm = new CachedCurve();
        this.mTmpPosition = new Vector3f();
        this.cm = cC;
    }

    @Override // com.sonyericsson.ui3d.extended.math.TrapezFunction
    public float getValue(float min, float max, float param) {
        this.cm.getPosition(param, this.mTmpPosition);
        return this.mTmpPosition.y;
    }

    public void dump(String name) throws Throwable {
        this.cm.dumpToMethod(name);
    }
}
