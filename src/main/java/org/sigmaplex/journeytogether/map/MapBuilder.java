package org.sigmaplex.journeytogether.map;

import java.io.File;

public class MapBuilder {
    public static File dataPath;
    public MapBuilder(){
    }

    public static void setDataPath(File path){
        dataPath = path;
    }

    public Map build(){
        if(dataPath == null){
            throw new IllegalStateException("You must set the path to the map data first");
        }
        MapData data = new MapData(dataPath);
        return new Map(data);
    }
}
