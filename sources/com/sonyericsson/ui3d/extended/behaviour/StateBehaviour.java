package com.sonyericsson.ui3d.extended.behaviour;

import com.sonyericsson.ui3d.core.behaviour.BehaviourCommon;
import com.sonyericsson.ui3d.core.behaviour.GroupBehaviour;
import com.sonyericsson.ui3d.core.node.Behaviour;
import java.util.Iterator;

/* loaded from: classes.dex */
public class StateBehaviour extends GroupBehaviour {
    protected int mCurrentState = -1;
    protected Behaviour mCurrentBehaviour = null;

    @Override // com.sonyericsson.ui3d.core.behaviour.GroupBehaviour, com.sonyericsson.ui3d.core.behaviour.BehaviourCommon, com.sonyericsson.ui3d.core.node.Behaviour
    public void behave(long deltaTime) {
        this.mCurrentBehaviour.behave(deltaTime);
    }

    public void setCurrentState(int state) {
        this.mCurrentState = state;
        this.mCurrentBehaviour = getBehaviourFromState(state);
    }

    public int getCurrentState() {
        return this.mCurrentState;
    }

    public Behaviour getCurrentBehaviour() {
        return this.mCurrentBehaviour;
    }

    public Behaviour getBehaviourFromState(int state) {
        Iterator i$ = this.mChildren.iterator();
        while (i$.hasNext()) {
            BehaviourCommon child = i$.next();
            if (child.getStateId() == state) {
                return child;
            }
        }
        return null;
    }
}
