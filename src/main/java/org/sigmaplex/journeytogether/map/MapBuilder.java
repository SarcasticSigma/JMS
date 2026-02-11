package org.sigmaplex.journeytogether.map;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.File;

public class MapBuilder {
    public static File dataPath;
    private static final Logger LOGGER = LogUtils.getLogger();


    //    Sets the datapath
    public static void setDataPath(File path) {
        LOGGER.debug("mapPath {}", path);
        dataPath = path;
    }

    // Builds a map from the pre-set data path
    public Map build() {
        if (dataPath == null) {
            throw new IllegalStateException("You must set the path to the map data first");
        }
        MapData data = new MapData(dataPath);
        return new Map(data);
    }

    //    Builds a map from a byte artifact. Need to use filesystem to prevent RAM hogging...
    public Map build(byte[] bytes) {
        // TODO: Create a temp directory and write the file.
        // TODO: Perform strict checking on file before ingestion.
//        MapData data = new MapData();
        return new Map(null);
    }
}
