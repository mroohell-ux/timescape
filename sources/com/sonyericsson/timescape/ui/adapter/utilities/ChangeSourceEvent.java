package com.sonyericsson.timescape.ui.adapter.utilities;

/* loaded from: classes.dex */
public class ChangeSourceEvent {
    public static final int DIRECTION_LEFT = 1;
    public static final int DIRECTION_RIGHT = 2;
    public static final int DIRECTION_UNKNOWN = 3;
    public static final int EVENT_TYPE_FROM_FACETS = 1;
    public static final int EVENT_TYPE_FROM_KEYBOARD = 3;
    public static final int EVENT_TYPE_FROM_SPLINE = 2;
    public int direction = 3;
    public int position = -1;
    public int eventType = 0;
    public float xVelocity = 0.0f;
    public float yVelocity = 0.0f;
    public float yPos = 0.0f;
    public float distance = 0.0f;
}
