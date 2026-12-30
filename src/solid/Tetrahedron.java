package solid;

import transform.Point3D;

import java.util.Arrays;

public class Tetrahedron extends Solid {
    public Tetrahedron() {
        vertexBuffer.add(new Point3D(-0.85, -0.55, -0.55)); // 0
        vertexBuffer.add(new Point3D(0.85, -0.55, -0.55)); // 1
        vertexBuffer.add(new Point3D(0, 0.9, -0.55)); // 2
        vertexBuffer.add(new Point3D(0, 0, 0.9)); // 3

        // Každá dvojice indexů určuje jednu hranu.
        indexBuffer.addAll(Arrays.asList(
                0, 1, 1, 2, 2, 0,
                0, 3, 1, 3, 2, 3
        ));
    }
}
