package solid;

import transform.Point3D;

public class Cone extends Solid {
    public Cone() {
        int n = 16;
        vertexBuffer.add(new Point3D(0, 0, 0.9));
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            vertexBuffer.add(new Point3D(0.8 * Math.cos(angle), 0.8 * Math.sin(angle), -0.7));

            // Vrchol má index 0, body kružnice mají indexy 1 až n.
            indexBuffer.add(i + 1);
            indexBuffer.add((i + 1) % n + 1);
            indexBuffer.add(0);
            indexBuffer.add(i + 1);
        }
    }
}
