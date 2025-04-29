package GUI;

import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.viewer.TileFactoryInfo;

public class CustomOfflineFactoryInfo extends TileFactoryInfo {

    private static final int MAX_ZOOM = 19;
    private static final int MIN_ZOOM = 0;

    public CustomOfflineFactoryInfo(String name, String filename) {
        super(name, MIN_ZOOM, MAX_ZOOM, 19, 256, true, true, filename,"x", "y", "z");
    }

    public String getTileUrl(int x, int y, int zoom)
    {
        int invZoom = MAX_ZOOM - zoom;
        String url = this.baseURL + "/" + invZoom + "/" + x + "/" + y + ".png";
        return url;
    }
}
