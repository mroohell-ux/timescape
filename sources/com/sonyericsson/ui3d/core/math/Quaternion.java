package com.sonyericsson.ui3d.core.math;

/* loaded from: classes.dex */
public class Quaternion {
    public float w;
    public float x;
    public float y;
    public float z;
    private static final Vector3f sTmpYaxis = new Vector3f();
    private static final Vector3f sTmpZaxis = new Vector3f();
    private static final Vector3f sTmpXaxis = new Vector3f();

    public Quaternion() {
        setIdentity();
    }

    public Quaternion(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Quaternion(Quaternion q) {
        set(q);
    }

    public void set(Quaternion q) {
        this.x = q.x;
        this.y = q.y;
        this.z = q.z;
        this.w = q.w;
    }

    public Quaternion setFromAxisAngle(float radians, Vector3f axis) {
        this.w = (float) Math.cos(radians / 2.0f);
        this.x = (float) Math.sin(radians / 2.0f);
        this.y = (float) Math.sin(radians / 2.0f);
        this.z = (float) Math.sin(radians / 2.0f);
        this.x *= axis.x;
        this.y *= axis.y;
        this.z *= axis.z;
        return this;
    }

    public Quaternion set(Vector3f xAxis, Vector3f yAxis, Vector3f zAxis) {
        return setFromRotationMatrix(xAxis.x, yAxis.x, zAxis.x, xAxis.y, yAxis.y, zAxis.y, xAxis.z, yAxis.z, zAxis.z);
    }

    public Quaternion setFromRotationMatrix(float[] matrixValues) {
        setFromRotationMatrix(matrixValues[0], matrixValues[1], matrixValues[2], matrixValues[4], matrixValues[5], matrixValues[6], matrixValues[8], matrixValues[9], matrixValues[10]);
        return this;
    }

    public Quaternion setFromRotationMatrix(float m00, float m01, float m02, float m10, float m11, float m12, float m20, float m21, float m22) {
        float tr = m00 + m11 + m22;
        if (tr > 0.0f) {
            float S = (float) (Math.sqrt(tr + 1.0d) * 2.0d);
            this.w = 0.25f * S;
            this.x = (m21 - m12) / S;
            this.y = (m02 - m20) / S;
            this.z = (m10 - m01) / S;
        } else {
            if ((m00 > m22) && ((m00 > m11 ? 1 : (m00 == m11 ? 0 : -1)) > 0)) {
                float S2 = (float) (Math.sqrt(((1.0d + m00) - m11) - m22) * 2.0d);
                this.w = (m21 - m12) / S2;
                this.x = 0.25f * S2;
                this.y = (m01 + m10) / S2;
                this.z = (m02 + m20) / S2;
            } else if (m11 > m22) {
                float S3 = (float) (Math.sqrt(((1.0d + m11) - m00) - m22) * 2.0d);
                this.w = (m02 - m20) / S3;
                this.x = (m01 + m10) / S3;
                this.y = 0.25f * S3;
                this.z = (m12 + m21) / S3;
            } else {
                float S4 = (float) (Math.sqrt(((1.0d + m22) - m00) - m11) * 2.0d);
                this.w = (m10 - m01) / S4;
                this.x = (m02 + m20) / S4;
                this.y = (m12 + m21) / S4;
                this.z = 0.25f * S4;
            }
        }
        return this;
    }

    public float[] convertToRotationMatrix(float[] matrixValues) {
        float xs = this.x * 2.0f;
        float ys = this.y * 2.0f;
        float zs = this.z * 2.0f;
        float wx = this.w * xs;
        float wy = this.w * ys;
        float wz = this.w * zs;
        float xx = this.x * xs;
        float xy = this.x * ys;
        float xz = this.x * zs;
        float yy = this.y * ys;
        float yz = this.y * zs;
        float zz = this.z * zs;
        matrixValues[0] = 1.0f - (yy + zz);
        matrixValues[1] = xy + wz;
        matrixValues[2] = xz - wy;
        matrixValues[3] = 0.0f;
        matrixValues[4] = xy - wz;
        matrixValues[5] = 1.0f - (xx + zz);
        matrixValues[6] = yz + wx;
        matrixValues[7] = 0.0f;
        matrixValues[8] = xz + wy;
        matrixValues[9] = yz - wx;
        matrixValues[10] = 1.0f - (xx + yy);
        matrixValues[11] = 0.0f;
        matrixValues[12] = 0.0f;
        matrixValues[13] = 0.0f;
        matrixValues[14] = 0.0f;
        matrixValues[15] = 1.0f;
        return matrixValues;
    }

    public Quaternion lookAt(Vector3f direction, Vector3f up) {
        sTmpZaxis.set(direction);
        sTmpZaxis.normalize();
        sTmpXaxis.set(up);
        sTmpXaxis.cross(direction);
        sTmpXaxis.normalize();
        sTmpYaxis.set(direction);
        sTmpYaxis.cross(sTmpXaxis);
        sTmpYaxis.normalize();
        set(sTmpXaxis, sTmpYaxis, sTmpZaxis);
        return this;
    }

    public float getNorm() {
        return (this.w * this.w) + (this.x * this.x) + (this.y * this.y) + (this.z * this.z);
    }

    public void setIdentity() {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.w = 1.0f;
    }

    public Quaternion slerp(Quaternion qa, Quaternion qb, float t) {
        float cosHalfTheta = (qa.w * qb.w) + (qa.x * qb.x) + (qa.y * qb.y) + (qa.z * qb.z);
        if (Math.abs(cosHalfTheta) >= 1.0d) {
            this.w = qa.w;
            this.x = qa.x;
            this.y = qa.y;
            this.z = qa.z;
        } else {
            float halfTheta = (float) Math.acos(cosHalfTheta);
            float sinHalfTheta = (float) Math.sqrt(1.0d - (cosHalfTheta * cosHalfTheta));
            if (Math.abs(sinHalfTheta) < 0.001d) {
                this.w = (qa.w * 0.5f) + (qb.w * 0.5f);
                this.x = (qa.x * 0.5f) + (qb.x * 0.5f);
                this.y = (qa.y * 0.5f) + (qb.y * 0.5f);
                this.z = (qa.z * 0.5f) + (qb.z * 0.5f);
            } else {
                float ratioA = (float) (Math.sin((1.0f - t) * halfTheta) / sinHalfTheta);
                float ratioB = (float) (Math.sin(t * halfTheta) / sinHalfTheta);
                this.w = (qa.w * ratioA) + (qb.w * ratioB);
                this.x = (qa.x * ratioA) + (qb.x * ratioB);
                this.y = (qa.y * ratioA) + (qb.y * ratioB);
                this.z = (qa.z * ratioA) + (qb.z * ratioB);
            }
        }
        return this;
    }

    public String toString() {
        return "Quaternion(" + this.x + "f, " + this.y + "f, " + this.z + "f, " + this.w + "f)";
    }
}
