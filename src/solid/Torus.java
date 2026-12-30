package solid;

import transform.Point3D;

public class Torus extends Solid {
    public Torus() {
        int rings = 20;
        int sides = 8;
        for (int i = 0; i < rings; i++) {
            double u = 2 * Math.PI * i / rings;
            for (int j = 0; j < sides; j++) {
                double v = 2 * Math.PI * j / sides;
                double r = 0.69 + 0.27 * Math.cos(v);
                vertexBuffer.add(new Point3D(r * Math.cos(u), r * Math.sin(u), 0.27 * Math.sin(v)));
            }
        }
        connectRings(rings, sides);
    }

    private void connectRings(int rings, int sides) {
        for (int i = 0; i < rings; i++) {
            int start = i * sides;
            int next = ((i + 1) % rings) * sides;
            for (int j = 0; j < sides; j++) {
                // Hrana po obvodu průřezu a spoj se sousedním průřezem.
                indexBuffer.add(start + j);
                indexBuffer.add(start + (j + 1) % sides);
                indexBuffer.add(start + j);
                indexBuffer.add(next + j);
            }
        }
    }
}
