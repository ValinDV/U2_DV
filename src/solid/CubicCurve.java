package solid;

import transform.Col;
import transform.Cubic;
import transform.Point3D;

public class CubicCurve extends Solid {
    private CubicCurve(Cubic curve, int rgb) {
        color = new Col(rgb);
        int segments = 100;
        for (int i = 0; i <= segments; i++) {
            vertexBuffer.add(curve.compute((double) i / segments));
            if (i > 0) {
                indexBuffer.add(i - 1);
                indexBuffer.add(i);
            }
        }
    }

    public static CubicCurve bezier(Point3D start, Point3D a, Point3D b, Point3D end) {
        return new CubicCurve(new Cubic(Cubic.BEZIER, start, a, b, end), 0x54f59b);
    }

    public static CubicCurve ferguson(Point3D start, Point3D a, Point3D b, Point3D end) {
        // Fergusonova matice očekává nejprve konce, potom tečné vektory.
        Point3D t0 = a.add(start.mul(-1));
        Point3D t1 = end.add(b.mul(-1));
        return new CubicCurve(new Cubic(Cubic.FERGUSON, start, end, t0, t1), 0xff9b45);
    }

    public static CubicCurve coons(Point3D start, Point3D a, Point3D b, Point3D end) {
        // Z rovnic 6*start = p0 + 4*a + b a 6*end = a + 4*b + p3
        // dopočítáme krajní řídicí body, aby křivka začala a skončila ve vrcholech.
        Point3D p0 = start.mul(6).add(a.mul(-4)).add(b.mul(-1));
        Point3D p3 = end.mul(6).add(a.mul(-1)).add(b.mul(-4));
        return new CubicCurve(new Cubic(Cubic.COONS, p0, a, b, p3), 0xf58aff);
    }
}
