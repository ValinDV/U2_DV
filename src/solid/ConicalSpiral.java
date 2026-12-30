package solid;

import transform.Col;
import transform.Point3D;

public class ConicalSpiral extends Solid {
    public ConicalSpiral() {
        color = new Col(0x00e5ff);
        int turns = 4;
        int segments = turns * 48;

        for (int i = 0; i <= segments; i++) {
            double t = (double) i / segments;
            double angle = 2 * Math.PI * turns * t;

            // Od vrcholu k podstavě roste poloměr a klesá výška kužele.
            double radius = 0.8 * t;
            double z = 0.9 - 1.6 * t;
            vertexBuffer.add(new Point3D(radius * Math.cos(angle), radius * Math.sin(angle), z));

            if (i > 0) {
                indexBuffer.add(i - 1);
                indexBuffer.add(i);
            }
        }
    }
}
