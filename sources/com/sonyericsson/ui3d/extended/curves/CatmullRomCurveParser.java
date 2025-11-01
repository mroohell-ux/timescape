package com.sonyericsson.ui3d.extended.curves;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.util.Log;
import android.util.Pair;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes.dex */
public class CatmullRomCurveParser {
    private Context mContext;

    public CatmullRomCurveParser(Context context) {
        this.mContext = context;
    }

    public boolean defineCurve(Curve curve, int resourceID, LinkedList<Pair<Float, Quaternion>> orientationPoints, Vector3f position) throws Resources.NotFoundException {
        if (this.mContext == null) {
            return false;
        }
        XmlResourceParser parser = null;
        try {
            parser = this.mContext.getResources().getXml(resourceID);
        } catch (Resources.NotFoundException e) {
            Log.e(UI3DUtil.LOG_TAG, "Error parsing curve resource.");
        }
        if (parser == null) {
            return false;
        }
        List<Vector3f> curveControlPoints = getCurveControlPoints(parser);
        if (curveControlPoints.size() > 0) {
            CurveInterpolator interpolator = new CatmullRomInterpolator();
            curve.define(interpolator, curveControlPoints, orientationPoints, position);
            return true;
        }
        parser.close();
        return false;
    }

    private List<Vector3f> getCurveControlPoints(XmlPullParser parser) {
        List<Vector3f> controlPoints = new LinkedList<>();
        while (parser.next() != 1) {
            try {
                if (parser.getEventType() == 2 && "point".equals(parser.getName())) {
                    Vector3f controlPoint = new Vector3f();
                    controlPoint.x = Float.parseFloat(parser.getAttributeValue(null, "x"));
                    controlPoint.y = Float.parseFloat(parser.getAttributeValue(null, "y"));
                    controlPoint.z = Float.parseFloat(parser.getAttributeValue(null, "z"));
                    controlPoints.add(controlPoint);
                }
            } catch (IOException e) {
                Log.e(UI3DUtil.LOG_TAG, "Error parsing spline points defintion.", e);
            } catch (XmlPullParserException e2) {
                Log.e(UI3DUtil.LOG_TAG, "Error parsing spline points defintion.", e2);
            }
        }
        return controlPoints;
    }
}
