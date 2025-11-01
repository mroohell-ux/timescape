package com.sonyericsson.ui3d.core.behaviour;

import com.sonyericsson.ui3d.core.animation.Tween;
import com.sonyericsson.ui3d.core.easing.Easing;
import com.sonyericsson.ui3d.core.easing.Quad;
import com.sonyericsson.ui3d.core.node.Behaviour;
import com.sonyericsson.ui3d.core.node.Node;

/* loaded from: classes.dex */
public abstract class BehaviourCommon implements Behaviour {
    protected final Easing mBehaviourCommonEasing;
    protected final Tween mBehaviourCommonTween;
    protected GroupBehaviour mParent;
    protected int mStateId;
    protected Node mTarget;

    @Override // com.sonyericsson.ui3d.core.node.Behaviour
    public abstract void behave(long j);

    public BehaviourCommon() {
        this.mTarget = null;
        this.mStateId = -1;
        this.mParent = null;
        this.mBehaviourCommonEasing = new Quad();
        this.mBehaviourCommonTween = new Tween(new Quad());
    }

    public BehaviourCommon(GroupBehaviour parent) {
        this.mTarget = null;
        this.mStateId = -1;
        this.mParent = null;
        this.mBehaviourCommonEasing = new Quad();
        this.mBehaviourCommonTween = new Tween(new Quad());
        this.mParent = parent;
        if (parent != null) {
            parent.add(this);
        }
    }

    @Override // com.sonyericsson.ui3d.core.node.Behaviour
    public Node getTarget() {
        return this.mTarget;
    }

    @Override // com.sonyericsson.ui3d.core.node.Behaviour, com.sonyericsson.timescape.splinelist.SplineListBehaviour
    public Behaviour setTarget(Node target) {
        this.mTarget = target;
        return this;
    }

    @Override // com.sonyericsson.ui3d.core.node.Behaviour
    public Behaviour setStateId(int id) {
        this.mStateId = id;
        return this;
    }

    @Override // com.sonyericsson.ui3d.core.node.Behaviour
    public int getStateId() {
        return this.mStateId;
    }

    @Override // com.sonyericsson.ui3d.core.node.Behaviour
    public boolean active() {
        return true;
    }
}
