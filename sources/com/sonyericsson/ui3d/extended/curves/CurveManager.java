package com.sonyericsson.ui3d.extended.curves;

import android.content.Context;
import android.util.Pair;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import java.util.ArrayList;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class CurveManager {
    public static final int CURVE_TYPE_BEIZER = 1;
    public static final int CURVE_TYPE_CATMULLROM = 0;
    private CatmullRomCurveParser mCatmullRomCurveParser;
    private ArrayList<CurveEntry> mCurveEntries = new ArrayList<>();
    private CurveEntry mCurrentCurveEntry = null;

    private static class CurveEntry {
        Curve mCurve;
        int mCurveId;

        public CurveEntry(Curve curve, int curveId) {
            this.mCurve = curve;
            this.mCurveId = curveId;
        }
    }

    public CurveManager(Context context) {
        this.mCatmullRomCurveParser = null;
        this.mCatmullRomCurveParser = new CatmullRomCurveParser(context);
    }

    public void addCurve(Curve curve, int curveId) {
        CurveEntry entry = new CurveEntry(curve, curveId);
        this.mCurveEntries.add(entry);
    }

    public boolean addAndParseCurve(Curve curve, int curveId, int resourceId, int curveType, LinkedList<Pair<Float, Quaternion>> orientationPoints, Vector3f position) {
        if (curveType == 0) {
            if (this.mCatmullRomCurveParser.defineCurve(curve, resourceId, orientationPoints, position)) {
                addCurve(curve, curveId);
                return true;
            }
        } else if (curveType == 1) {
        }
        return false;
    }

    public Curve getCurrentCurve() {
        return this.mCurrentCurveEntry.mCurve;
    }

    public int getCurrentCurveId() {
        return this.mCurrentCurveEntry.mCurveId;
    }

    private CurveEntry getCurveEntry(int curveId) {
        int length = this.mCurveEntries.size();
        for (int i = 0; i < length; i++) {
            CurveEntry entry = this.mCurveEntries.get(i);
            if (entry.mCurveId == curveId) {
                return entry;
            }
        }
        return null;
    }

    public Curve getCurve(int curveId) {
        CurveEntry entry = getCurveEntry(curveId);
        if (entry != null) {
            return entry.mCurve;
        }
        return null;
    }

    public void setCurrentCurve(int curveId) {
        this.mCurrentCurveEntry = getCurveEntry(curveId);
    }

    public void debugDump(int curveId) {
        Curve curve = getCurve(curveId);
        curve.debugDump();
    }

    public void dumpCurves(String[] names) {
        int nbrOfEntries = this.mCurveEntries.size();
        if (nbrOfEntries == names.length) {
            for (int i = 0; i < nbrOfEntries; i++) {
                CurveEntry cE = this.mCurveEntries.get(i);
                cE.mCurve.dumpToMethod(names[i]);
            }
        }
    }
}
