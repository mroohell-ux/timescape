package com.sonyericsson.ui3d.core.node;

import java.util.ArrayList;

/* loaded from: classes.dex */
public abstract class RenderList {
    public abstract void addNode(Node node, int i);

    public abstract ArrayList<TypeNode> getTypes();

    public abstract void sort();

    public static class TypeNode {
        private static final String TAG = "TypeNode";
        public ArrayList<Node> mNodes = new ArrayList<>();
        public final int mType;

        public TypeNode(int type) {
            this.mType = type;
        }

        public void addNode(Node node) {
            this.mNodes.add(node);
        }

        public ArrayList<Node> getArray() {
            return this.mNodes;
        }

        public void sort() {
            int i = this.mNodes.size();
            while (true) {
                i--;
                if (i >= 0) {
                    for (int j = 0; j < i; j++) {
                        if (this.mNodes.get(j).getParent().getTranslation().z > this.mNodes.get(j + 1).getParent().getTranslation().z) {
                            Node tmp = this.mNodes.get(j);
                            this.mNodes.set(j, this.mNodes.get(j + 1));
                            this.mNodes.set(j + 1, tmp);
                        }
                    }
                } else {
                    return;
                }
            }
        }
    }
}
