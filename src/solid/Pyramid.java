package solid;

import transform.Point3D;

import java.util.Arrays;

public class Pyramid extends Solid {
    public Pyramid() {
        vertexBuffer.add(new Point3D(-0.7, -0.7, -0.65)); // 0
        vertexBuffer.add(new Point3D(0.7, -0.7, -0.65)); // 1
        vertexBuffer.add(new Point3D(0.7, 0.7, -0.65)); // 2
        vertexBuffer.add(new Point3D(-0.7, 0.7, -0.65)); // 3
        vertexBuffer.add(new Point3D(0, 0, 0.9)); // 4

        // Každá dvojice indexů určuje jednu hranu.
        indexBuffer.addAll(Arrays.asList(
                0, 1, 1, 2, 2, 3, 3, 0,
                0, 4, 1, 4, 2, 4, 3, 4
        ));
    }
}
