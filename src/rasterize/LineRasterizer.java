package rasterize;

import raster.Raster;
import transform.Col;

public abstract class LineRasterizer {
    protected final Raster raster;
    protected Col color = new Col(0xffffff);

    protected LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public abstract void rasterize(int x1, int y1, int x2, int y2);

    public void setColor(Col color) {
        this.color = color;
    }
}
