package com.sonyericsson.ui3d.core.node;

/* loaded from: classes.dex */
public class PickResult {
    private Node mNode = null;
    private float mDist = Float.POSITIVE_INFINITY;

    public void add(Node node, float distance) {
        if (node == null || distance < this.mDist) {
            this.mNode = node;
            this.mDist = distance;
        }
    }

    public Node getResult() {
        return this.mNode;
    }

    public boolean hasResult() {
        return this.mNode != null;
    }

    public String toString() {
        return this.mNode != null ? "s: " + this.mNode.toString() + ", d: " + this.mDist : "empty";
    }
}
