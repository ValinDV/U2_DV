package solid;

import transform.Point3D;

import java.util.Arrays;

public class Octahedron extends Solid {
    public Octahedron() {
        vertexBuffer.add(new Point3D(1, 0, 0)); // 0
        vertexBuffer.add(new Point3D(0, 1, 0)); // 1
        vertexBuffer.add(new Point3D(-1, 0, 0)); // 2
        vertexBuffer.add(new Point3D(0, -1, 0)); // 3
        vertexBuffer.add(new Point3D(0, 0, 1)); // 4
        vertexBuffer.add(new Point3D(0, 0, -1)); // 5

        // Každá dvojice indexů určuje jednu hranu.
        indexBuffer.addAll(Arrays.asList(
                0, 1, 1, 2, 2, 3, 3, 0,
                0, 4, 1, 4, 2, 4, 3, 4,
                0, 5, 1, 5, 2, 5, 3, 5
        ));
    }
}
