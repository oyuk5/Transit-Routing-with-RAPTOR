
package GUI.Utilities.Map;

import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.viewer.TileFactoryInfo;
public class CustomOfflineFactoryInfo extends TileFactoryInfo {



    public CustomOfflineFactoryInfo(String name, String filename) {
        super(name, 3, 8, 19, 128, true, true, filename,"x", "y", "z");
    }

    //Selects different versions of the map based on the zoom level
    public String getTileUrl(int x, int y, int zoom)
    {
        int invZoom = 19 - zoom;
        String url = this.baseURL + "/" + invZoom + "/" + x + "/" + y + ".png";
        return url;
    }
}