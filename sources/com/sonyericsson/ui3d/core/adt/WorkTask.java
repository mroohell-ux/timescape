package com.sonyericsson.ui3d.core.adt;

import com.sonyericsson.ui3d.core.node.Node;

/* loaded from: classes.dex */
public abstract class WorkTask {
    public Node mOwner;
    public long mThreadSafeTileDataVersion = -1;

    public abstract void execute();

    public WorkTask(Node owner) {
        this.mOwner = owner;
    }
}
