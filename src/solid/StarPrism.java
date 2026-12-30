package solid;

import transform.Point3D;

public final class StarPrism extends Solid {
    public StarPrism() {
        int n = 10;
        for (int i = 0; i < n; i++) {
            double angle = Math.PI / 2 + 2 * Math.PI * i / n;
            // Střídáním dvou poloměrů vzniká pět cípů.
            double radius = i % 2 == 0 ? 1 : 0.45;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            vertexBuffer.add(new Point3D(x, y, -0.45));
            vertexBuffer.add(new Point3D(x, y, 0.45));
        }
        connectBases(n);
    }
}
