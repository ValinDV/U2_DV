package solid;

import transform.Point3D;

import java.util.Arrays;

public class Pyramid extends Solid {
    public Pyramid() {
        vertexBuffer.add(new Point3D(-0.7, -0.7, -0.65));
        vertexBuffer.add(new Point3D(0.7, -0.7, -0.65));
        vertexBuffer.add(new Point3D(0.7, 0.7, -0.65));
        vertexBuffer.add(new Point3D(-0.7, 0.7, -0.65));
        vertexBuffer.add(new Point3D(0, 0, 0.9));

        indexBuffer.addAll(Arrays.asList(
                0, 1, 1, 2, 2, 3, 3, 0,
                0, 4, 1, 4, 2, 4, 3, 4
        ));
    }
}
