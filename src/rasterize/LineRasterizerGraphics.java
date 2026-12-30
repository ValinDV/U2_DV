package rasterize;

import raster.Raster;

import java.awt.*;

public class LineRasterizerGraphics extends LineRasterizer {

    public LineRasterizerGraphics(Raster raster) {
        super(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        Graphics g = raster.getImage().getGraphics();
        try {
            g.setColor(new Color(color.getRGB()));
            g.drawLine(x1, y1, x2, y2);
        } finally {
            g.dispose();
        }
    }
}
