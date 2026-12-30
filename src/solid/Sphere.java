package solid;

import transform.Point3D;

public class Sphere extends Solid {
    public Sphere() {
        int meridians = 12;
        int parallels = 7;
        double radius = 0.86;
        // Oba póly jsou společné pro všechny poledníky.
        vertexBuffer.add(new Point3D(0, 0, -radius));
        vertexBuffer.add(new Point3D(0, 0, radius));
        for (int i = 0; i < parallels; i++) {
            double latitude = Math.PI * (i + 1) / (parallels + 1) - Math.PI / 2;
            double r = radius * Math.cos(latitude);
            int start = vertexBuffer.size();
            for (int j = 0; j < meridians; j++) {
                double angle = 2 * Math.PI * j / meridians;
                vertexBuffer.add(new Point3D(r * Math.cos(angle), r * Math.sin(angle),
                        radius * Math.sin(latitude)));

                int current = start + j;
                indexBuffer.add(current);
                indexBuffer.add(start + (j + 1) % meridians);
                indexBuffer.add(current);
                indexBuffer.add(i == 0 ? 0 : current - meridians);
                if (i == parallels - 1) {
                    indexBuffer.add(current);
                    indexBuffer.add(1);
                }
            }
        }
    }
}
