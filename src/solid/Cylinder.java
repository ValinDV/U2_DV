package solid;

import transform.Point3D;

public final class Cylinder extends Solid {
    public Cylinder() {
        int n = 16;
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            double x = 0.7 * Math.cos(angle);
            double y = 0.7 * Math.sin(angle);
            vertexBuffer.add(new Point3D(x, y, -0.7));
            vertexBuffer.add(new Point3D(x, y, 0.7));
        }
        connectBases(n);
    }
}
