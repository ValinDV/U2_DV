package renderer;

import rasterize.LineRasterizer;
import solid.ConicalSpiral;
import solid.CubicCurve;
import solid.Solid;
import solid.Torus;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import transform.Col;
import transform.Mat4;
import transform.Point3D;
import transform.Vec3D;

public class Renderer {
    private int width;
    private int height;
    private LineRasterizer lineRasterizer;

    private Mat4 view;
    private Mat4 proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    private Vec3D project(Point3D point, Mat4 mvp) {
        Point3D p = point.mul(mvp);
        double w = p.getW();
        // Přísné ořezání před dělením souřadnic hodnotou w.
        if (w <= 0 || Math.abs(p.getX()) > w || Math.abs(p.getY()) > w
                || p.getZ() < 0 || p.getZ() > w) {
            return null;
        }
        return transformToWindow(p.mul(1 / w).ignoreW());
    }

    private Vec3D[] vertices(Solid solid) {
        Mat4 mvp = solid.getModel().mul(view).mul(proj);
        Vec3D[] points = new Vec3D[solid.getVertexBuffer().size()];
        for (int i = 0; i < points.length; i++) {
            points[i] = project(solid.getVertexBuffer().get(i), mvp);
        }
        return points;
    }

    public void render(Solid solid, boolean selected) {
        lineRasterizer.setColor(selected ? new Col(0xffff00) : solid.getColor());
        Vec3D[] points = vertices(solid);
        var indices = solid.getIndexBuffer();
        for (int i = 0; i < indices.size(); i += 2) {
            Vec3D a = points[indices.get(i)];
            Vec3D b = points[indices.get(i + 1)];
            if (a == null || b == null) continue;
            lineRasterizer.rasterize(
                    (int) Math.round(a.getX()), (int) Math.round(a.getY()),
                    (int) Math.round(b.getX()), (int) Math.round(b.getY()));
        }
    }

    public boolean contains(Solid solid, int x, int y) {
        Vec3D[] points = vertices(solid);
        boolean curve = solid instanceof ConicalSpiral || solid instanceof CubicCurve;
        double tolerance = curve ? 3 : 5;
        Vec3D center = project(new Point3D(0, 0, 0), solid.getModel().mul(view).mul(proj));
        var indices = solid.getIndexBuffer();
        for (int i = 0; i < indices.size(); i += 2) {
            Vec3D a = points[indices.get(i)];
            Vec3D b = points[indices.get(i + 1)];
            if (a == null || b == null) continue;
            if (Line2D.ptSegDist(a.getX(), a.getY(), b.getX(), b.getY(), x, y) <= tolerance) {
                return true;
            }
            // U křivek a toru testujeme jen vzdálenost od hran.
            if (!curve && !(solid instanceof Torus) && center != null) {
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(center.getX(), center.getY());
                triangle.lineTo(a.getX(), a.getY());
                triangle.lineTo(b.getX(), b.getY());
                triangle.closePath();
                if (triangle.contains(x, y)) return true;
            }
        }
        return false;
    }

    public Vec3D transformToWindow(Vec3D vec) {
        return vec.mul(new Vec3D(1, -1, 1))
                .add(new Vec3D(1, 1, 0))
                .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
