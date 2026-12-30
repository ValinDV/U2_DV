package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transform.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Controller3D {
    private final Panel panel;
    private Camera camera;
    private final Renderer renderer;
    private final Solid[] axes = {new AxisX(), new AxisY(), new AxisZ()};
    private final Solid[] objects = {
            new Tetrahedron(), new Pyramid(), new Octahedron(),
            new Cone(), new Cylinder(), new StarPrism(),
            new Torus(), new Sphere()
    };

    private final Solid[] curves;
    private final Mat4 perspective;
    private final Mat4 orthographic;
    private boolean perspectiveActive = true;
    private int selectedAxis = KeyEvent.VK_X;
    private Solid selected = objects[0];

    public Controller3D(Panel panel) {
        this.panel = panel;
        LineRasterizer lineRasterizer = new LineRasterizerGraphics(panel.getRaster());

        this.camera = new Camera()
                .withPosition(new Vec3D(4.3, -9.6, 8.15))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-25))
                .withFirstPerson(true);

        double ratio = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        perspective = new Mat4PerspRH(Math.toRadians(46), ratio, 0.1, 100);
        orthographic = new Mat4OrthoRH(11, 11 * ratio, 0.1, 100);

        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                perspective
        );

        objects[0].setModel(new Mat4Transl(2.2, 0, 1));
        objects[1].setModel(new Mat4RotZ(0.35).mul(new Mat4Transl(4.6, 0, 1)));
        objects[2].setModel(new Mat4RotZ(0.35).mul(new Mat4Transl(7, 0, 1)));

        objects[3].setModel(new Mat4Transl(2.2, 0, 3.7));
        objects[4].setModel(new Mat4Transl(4.6, 0, 3.7));
        objects[5].setModel(new Mat4RotX(0.85).mul(new Mat4Transl(7, 0, 3.7)));

        objects[6].setModel(new Mat4RotX(0.72).mul(new Mat4Transl(3.4, 0, 6.15)));
        objects[7].setModel(new Mat4Transl(5.8, 0, 6.15));

        var tetrahedron = objects[0].getVertexBuffer();
        var pyramid = objects[1].getVertexBuffer();
        var octahedron = objects[2].getVertexBuffer();

        curves = new Solid[] {
            CubicCurve.bezier(tetrahedron.get(0), new Point3D(-1.5, -0.5, 1.05),
                    new Point3D(1.3, 0.6, 0.8), tetrahedron.get(1)),
            CubicCurve.ferguson(pyramid.get(0), new Point3D(4, -2, 0.6),
                    new Point3D(3, 1, 0.2), pyramid.get(4)),
            CubicCurve.coons(octahedron.get(5), new Point3D(1.75, -0.5, -0.6),
                    new Point3D(1.75, 0.5, 0.6), octahedron.get(4)),
            new ConicalSpiral()
        };
        // Každá křivka začíná ve stejném souřadnicovém systému jako její těleso.
        for (int i = 0; i < curves.length; i++) {
            curves[i].setModel(objects[i].getModel());
        }

        initListeners();
        drawScene();
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {
            private int lastX, lastY;

            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                lastX = e.getX();
                lastY = e.getY();
                if (e.getButton() != MouseEvent.BUTTON1) return;
                selected = pickObject(e.getX(), e.getY());
                drawScene();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if ((e.getModifiersEx() & MouseEvent.BUTTON3_DOWN_MASK) == 0) return;
                camera = camera.addAzimuth((lastX - e.getX()) * 0.005)
                        .addZenith((lastY - e.getY()) * 0.005);
                lastX = e.getX();
                lastY = e.getY();
                drawScene();
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> camera = camera.forward(0.5);
                    case KeyEvent.VK_S -> camera = camera.backward(0.5);
                    case KeyEvent.VK_A -> camera = camera.left(0.5);
                    case KeyEvent.VK_D -> camera = camera.right(0.5);
                    case KeyEvent.VK_Q -> camera = camera.addAzimuth(Math.toRadians(3));
                    case KeyEvent.VK_E -> camera = camera.addAzimuth(Math.toRadians(-3));
                    case KeyEvent.VK_SHIFT -> camera = camera.up(0.25);
                    case KeyEvent.VK_CONTROL -> camera = camera.down(0.25);
                    case KeyEvent.VK_P -> {
                        perspectiveActive = !perspectiveActive;
                        renderer.setProj(perspectiveActive ? perspective : orthographic);
                    }
                    case KeyEvent.VK_X, KeyEvent.VK_Y, KeyEvent.VK_Z -> selectedAxis = e.getKeyCode();
                    case KeyEvent.VK_LEFT -> moveSelected(-0.1);
                    case KeyEvent.VK_RIGHT -> moveSelected(0.1);
                    case KeyEvent.VK_UP -> rotateSelected(Math.toRadians(5));
                    case KeyEvent.VK_DOWN -> rotateSelected(Math.toRadians(-5));
                    case KeyEvent.VK_R, KeyEvent.VK_F -> {
                        if (selected == null) return;
                        double factor = e.getKeyCode() == KeyEvent.VK_R ? 1.1 : 1 / 1.1;
                        // Měřítko aplikujeme před posunutím, aby objekt zůstal na místě.
                        selected.setModel(new Mat4Scale(factor).mul(selected.getModel()));
                    }
                    default -> { return; }
                }
                drawScene();
            }
        });
    }

    private Solid pickObject(int x, int y) {
        // Na křivky lze kliknout i uvnitř průmětu tělesa.
        for (Solid curve : curves) {
            if (renderer.contains(curve, x, y)) return curve;
        }
        for (Solid object : objects) {
            if (renderer.contains(object, x, y)) return object;
        }
        return null;
    }

    private void moveSelected(double distance) {
        if (selected == null) return;

        Mat4 shift = switch (selectedAxis) {
            case KeyEvent.VK_X -> new Mat4Transl(distance, 0, 0);
            case KeyEvent.VK_Y -> new Mat4Transl(0, distance, 0);
            default -> new Mat4Transl(0, 0, distance);
        };
        selected.setModel(selected.getModel().mul(shift));
    }

    private void rotateSelected(double angle) {
        if (selected == null) return;

        Mat4 rotation = switch (selectedAxis) {
            case KeyEvent.VK_X -> new Mat4RotX(angle);
            case KeyEvent.VK_Y -> new Mat4RotY(angle);
            default -> new Mat4RotZ(angle);
        };

        // Osa rotace prochází počátkem vybraného objektu a je rovnoběžná s vybranou osou scény.
        Mat4 model = selected.getModel();
        Point3D center = new Point3D(0, 0, 0).mul(model);
        Mat4 toOrigin = new Mat4Transl(-center.getX(), -center.getY(), -center.getZ());
        Mat4 back = new Mat4Transl(center.getX(), center.getY(), center.getZ());
        selected.setModel(model.mul(toOrigin).mul(rotation).mul(back));
    }

    private void drawScene() {
        renderer.setView(camera.getViewMatrix());
        panel.getRaster().clear();
        for (Solid axis : axes) {
            renderer.render(axis, false);
        }
        for (Solid object : objects) {
            renderer.render(object, object == selected);
        }
        for (Solid curve : curves) {
            renderer.render(curve, curve == selected);
        }
        panel.repaint();
    }
}
