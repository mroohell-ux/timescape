package com.sonyericsson.ui3d.core.renderlist;

import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.node.RenderList;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class RenderListImpl extends RenderList {
    private ArrayList<RenderList.TypeNode> mTypes = new ArrayList<>();

    @Override // com.sonyericsson.ui3d.core.node.RenderList
    public void addNode(Node node, int type) {
        if (type != 0) {
            type = 1;
        }
        getTypeNode(type).addNode(node);
    }

    private RenderList.TypeNode getTypeNode(int type) {
        Iterator i$ = this.mTypes.iterator();
        while (i$.hasNext()) {
            RenderList.TypeNode a = i$.next();
            if (a.mType == type) {
                return a;
            }
        }
        RenderList.TypeNode typeNode = new RenderList.TypeNode(type);
        this.mTypes.add(typeNode);
        return typeNode;
    }

    @Override // com.sonyericsson.ui3d.core.node.RenderList
    public void sort() {
        Iterator i$ = this.mTypes.iterator();
        while (i$.hasNext()) {
            RenderList.TypeNode typeNode = i$.next();
            typeNode.sort();
        }
    }

    @Override // com.sonyericsson.ui3d.core.node.RenderList
    public ArrayList<RenderList.TypeNode> getTypes() {
        return this.mTypes;
    }
}
