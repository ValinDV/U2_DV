package raster;

import java.awt.image.BufferedImage;

public interface Raster {
    int getWidth();
    int getHeight();
    void clear();
    BufferedImage getImage();
}
