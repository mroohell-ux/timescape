package com.sonyericsson.ui3d.core.behaviour;

import com.sonyericsson.ui3d.core.node.Behaviour;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class GroupBehaviour extends BehaviourCommon {
    private static final String TAG = "GroupBehaviour";
    protected ArrayList<BehaviourCommon> mChildren;

    public GroupBehaviour() {
        this.mChildren = new ArrayList<>();
    }

    public GroupBehaviour(GroupBehaviour parent) {
        super(parent);
        this.mChildren = new ArrayList<>();
    }

    @Override // com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        Iterator i$ = this.mChildren.iterator();
        while (i$.hasNext()) {
            BehaviourCommon child = i$.next();
            child.behave(deltaTime);
        }
    }

    public void add(int index, BehaviourCommon object) {
        this.mChildren.add(index, object);
    }

    public boolean add(BehaviourCommon object) {
        return this.mChildren.add(object);
    }

    public void clear() {
        this.mChildren.clear();
    }

    public Behaviour get(int index) {
        return this.mChildren.get(index);
    }

    public Behaviour remove(int index) {
        return this.mChildren.remove(index);
    }

    public boolean remove(Object object) {
        return this.mChildren.remove(object);
    }

    public int size() {
        return this.mChildren.size();
    }
}
