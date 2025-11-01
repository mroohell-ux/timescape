package com.sonyericsson.ui3d.core.node;

import android.opengl.Matrix;
import com.sonyericsson.ui3d.core.camera.Camera;
import com.sonyericsson.ui3d.core.entity.Entity;
import com.sonyericsson.ui3d.core.math.Quaternion;
import com.sonyericsson.ui3d.core.math.Transformation;
import com.sonyericsson.ui3d.core.math.Vector3f;
import com.sonyericsson.ui3d.core.mesh.AABoundingBox;
import com.sonyericsson.ui3d.core.mesh.Ray;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Stack;
import java.util.Vector;

/* loaded from: classes.dex */
public class Node implements Iterable<Node> {
    protected static final String TAG = "Node";
    protected Behaviour mBehaviour;
    protected ArrayList<Node> mChildren;
    private DepthFirstIterator mDepthFirstIterator;
    private boolean mDirty;
    protected Entity mEntity;
    private Transformation mLastTransformation;
    private boolean mMMatrixDirty;
    private float[] mMMatrixIncludingParents;
    private float[] mMMatrixLocal;
    private String mName;
    private Node mParent;
    private boolean mRunning;
    private float[] mTmpMatrix;
    private float[] mTmpMatrix2;
    private Transformation mTransformation;
    protected boolean mVisible;

    public Node() {
        this("root", null);
    }

    public Node(String name) {
        this(name, null);
    }

    public Node(Node parent) {
        this("root", parent);
    }

    public Node(String name, Node parent) {
        this.mVisible = true;
        this.mChildren = new ArrayList<>();
        this.mMMatrixIncludingParents = new float[16];
        this.mMMatrixLocal = new float[16];
        this.mTmpMatrix = new float[16];
        this.mTmpMatrix2 = new float[16];
        this.mTransformation = new Transformation();
        this.mLastTransformation = new Transformation();
        this.mMMatrixDirty = true;
        this.mRunning = true;
        this.mName = name;
        this.mEntity = new Entity();
        setParent(parent);
        if (getParent() != null) {
            getParent().add(this);
        }
        this.mEntity.setEnables(new int[0]);
        this.mEntity.setDisables(new int[0]);
        this.mEntity.setSFactor(1);
        this.mEntity.setDFactor(0);
        this.mEntity.setDepthFunc(513);
        Matrix.setIdentityM(this.mMMatrixLocal, 0);
    }

    public void setName(String mName) {
        this.mName = mName;
    }

    public String getName() {
        return this.mName;
    }

    public void update(long deltaTime) {
        if (this.mBehaviour != null) {
            this.mBehaviour.behave(deltaTime);
        }
        int length = this.mChildren.size();
        for (int i = 0; i < length; i++) {
            this.mChildren.get(i).update(deltaTime);
        }
    }

    public void render(Camera camera, long deltaTime) {
        if (this.mRunning && this.mVisible && this.mEntity != null) {
            this.mEntity.render(camera, deltaTime);
        }
    }

    public Node getNodesUnderRay(Ray ray) {
        if (this.mVisible && this.mEntity.isPickable() && this.mEntity.getMesh() != null) {
            float[] distance = new float[1];
            AABoundingBox boundingBox = this.mEntity.getBoundingBox();
            if (boundingBox == null) {
                boundingBox = new AABoundingBox();
            } else {
                boundingBox.reset();
            }
            boundingBox.transform(getModelMatrixIncludingParents(), this.mEntity.getMesh().getBoundingBox());
            if (boundingBox.intersects(ray, distance)) {
                return this;
            }
        }
        int length = this.mChildren.size();
        for (int i = 0; i < length; i++) {
            Node child = this.mChildren.get(i);
            Node result = child.getNodesUnderRay(ray);
            if (result != null) {
                return child;
            }
        }
        return null;
    }

    public void add(int index, Node object) {
        this.mChildren.add(index, object);
        getRoot().setDirty(true);
    }

    public boolean add(Node object) {
        boolean added = this.mChildren.add(object);
        if (added) {
            getRoot().setDirty(true);
        }
        return added;
    }

    public void setDirty(boolean dirty) {
        this.mDirty = dirty;
    }

    public boolean isDirty() {
        return this.mDirty;
    }

    public void clear() {
        this.mChildren.clear();
    }

    public Node get(int index) {
        return this.mChildren.get(index);
    }

    public ArrayList<Node> getChildren() {
        return this.mChildren;
    }

    public Node remove(int index) {
        return this.mChildren.remove(index);
    }

    public boolean remove(Object object) {
        return this.mChildren.remove(object);
    }

    public int size() {
        return this.mChildren.size();
    }

    public float[] getModelMatrixIncludingParents() {
        if (this.mMMatrixDirty) {
            this.mLastTransformation.mRotation.set(this.mTransformation.mRotation);
            this.mLastTransformation.mTranslation.set(this.mTransformation.mTranslation);
            this.mLastTransformation.mScale.set(this.mTransformation.mScale);
            Matrix.setIdentityM(this.mMMatrixLocal, 0);
            Matrix.translateM(this.mMMatrixLocal, 0, this.mTransformation.mTranslation.x, this.mTransformation.mTranslation.y, this.mTransformation.mTranslation.z);
            this.mTransformation.mRotation.convertToRotationMatrix(this.mTmpMatrix);
            Matrix.multiplyMM(this.mTmpMatrix2, 0, this.mMMatrixLocal, 0, this.mTmpMatrix, 0);
            System.arraycopy(this.mTmpMatrix2, 0, this.mMMatrixLocal, 0, 16);
            Matrix.scaleM(this.mMMatrixLocal, 0, this.mTransformation.mScale.x, this.mTransformation.mScale.y, this.mTransformation.mScale.z);
            if (this.mParent != null) {
                float[] parentMatrix = this.mParent.getModelMatrixIncludingParents();
                Matrix.multiplyMM(this.mMMatrixIncludingParents, 0, parentMatrix, 0, this.mMMatrixLocal, 0);
            } else {
                System.arraycopy(this.mMMatrixLocal, 0, this.mMMatrixIncludingParents, 0, 16);
            }
            this.mMMatrixDirty = false;
        }
        return this.mMMatrixIncludingParents;
    }

    protected void setModelMatrixDirty() {
        this.mMMatrixDirty = true;
        if (this.mVisible) {
            UI3DUtil.enableRedraw();
        }
        int length = this.mChildren.size();
        for (int i = 0; i < length; i++) {
            this.mChildren.get(i).setModelMatrixDirty();
        }
    }

    public Quaternion getRotation() {
        return this.mTransformation.mRotation;
    }

    public void setRotation(Quaternion rotation) {
        if (rotation.x < this.mLastTransformation.mRotation.x - 0.001f || rotation.x > this.mLastTransformation.mRotation.x + 0.001f || rotation.y < this.mLastTransformation.mRotation.y - 0.001f || rotation.y > this.mLastTransformation.mRotation.y + 0.001f || rotation.z < this.mLastTransformation.mRotation.z - 0.001f || rotation.z > this.mLastTransformation.mRotation.z + 0.001f || rotation.w < this.mLastTransformation.mRotation.w - 0.001f || rotation.w > this.mLastTransformation.mRotation.w + 0.001f) {
            setModelMatrixDirty();
        }
        this.mTransformation.mRotation.set(rotation);
    }

    public Vector3f getTranslation() {
        return this.mTransformation.mTranslation;
    }

    public void setTranslation(Vector3f translation) {
        if (translation.x < this.mLastTransformation.mTranslation.x - 0.001f || translation.x > this.mLastTransformation.mTranslation.x + 0.001f || translation.y < this.mLastTransformation.mTranslation.y - 0.001f || translation.y > this.mLastTransformation.mTranslation.y + 0.001f || translation.z < this.mLastTransformation.mTranslation.z - 0.001f || translation.z > this.mLastTransformation.mTranslation.z + 0.001f) {
            setModelMatrixDirty();
        }
        this.mTransformation.mTranslation.x = translation.x;
        this.mTransformation.mTranslation.y = translation.y;
        this.mTransformation.mTranslation.z = translation.z;
    }

    public Vector3f getScale() {
        return this.mTransformation.mScale;
    }

    public void setScale(Vector3f scale) {
        if (scale.x < this.mLastTransformation.mScale.x - 0.001f || scale.x > this.mLastTransformation.mScale.x + 0.001f || scale.y < this.mLastTransformation.mScale.y - 0.001f || scale.y > this.mLastTransformation.mScale.y + 0.001f || scale.z < this.mLastTransformation.mScale.z - 0.001f || scale.z > this.mLastTransformation.mScale.z + 0.001f) {
            setModelMatrixDirty();
        }
        this.mTransformation.mScale.x = scale.x;
        this.mTransformation.mScale.y = scale.y;
        this.mTransformation.mScale.z = scale.z;
    }

    public Behaviour getBehaviour() {
        return this.mBehaviour;
    }

    public void setBehaviour(Behaviour behaviour) {
        this.mBehaviour = behaviour;
    }

    public void setParent(Node mParent) {
        this.mParent = mParent;
    }

    public Node getParent() {
        return this.mParent;
    }

    public Node getRoot() {
        return this.mParent == null ? this : this.mParent.getRoot();
    }

    public void setVisible(boolean visible) {
        this.mVisible = visible;
        int length = this.mChildren.size();
        for (int i = 0; i < length; i++) {
            this.mChildren.get(i).setVisible(visible);
        }
    }

    public boolean isVisible() {
        return this.mVisible;
    }

    public boolean isLeaf() {
        return this.mChildren.size() == 0;
    }

    public void reinitialize() {
        if (this.mEntity != null) {
            this.mEntity.reinitialize();
        }
        int length = this.mChildren.size();
        for (int i = 0; i < length; i++) {
            this.mChildren.get(i).reinitialize();
        }
    }

    public void setEntity(Entity entity) {
        this.mEntity = entity;
        this.mEntity.setOwner(this);
    }

    public Entity getEntity() {
        return this.mEntity;
    }

    @Override // java.lang.Iterable
    public Iterator<Node> iterator() {
        if (this.mDepthFirstIterator == null) {
            this.mDepthFirstIterator = new DepthFirstIterator();
        } else {
            this.mDepthFirstIterator.init();
        }
        return this.mDepthFirstIterator;
    }

    public Node[] asArray() {
        Vector<Node> v = new Vector<>();
        Iterator<Node> iter = iterator();
        while (iter.hasNext()) {
            v.add(iter.next());
        }
        return (Node[]) v.toArray(new Node[0]);
    }

    private class DepthFirstIterator implements Iterator<Node> {
        private Stack<Node> mStack = new Stack<>();

        public DepthFirstIterator() {
            init();
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return !this.mStack.empty();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // java.util.Iterator
        public Node next() {
            if (!hasNext()) {
                return null;
            }
            Node node = this.mStack.pop();
            for (int i = node.mChildren.size() - 1; i >= 0; i--) {
                this.mStack.push(node.mChildren.get(i));
            }
            return node;
        }

        @Override // java.util.Iterator
        public void remove() {
            throw new UnsupportedOperationException();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void init() {
            this.mStack.clear();
            Node root = Node.this.getRoot();
            if (root != null) {
                this.mStack.push(root);
            }
        }
    }
}
