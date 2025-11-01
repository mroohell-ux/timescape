package com.sonyericsson.ui3d.core.node;

/* loaded from: classes.dex */
public interface Behaviour {
    boolean active();

    void behave(long j);

    int getStateId();

    Node getTarget();

    Behaviour setStateId(int i);

    Behaviour setTarget(Node node);
}
