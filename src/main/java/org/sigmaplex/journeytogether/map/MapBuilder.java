package org.sigmaplex.journeytogether.map;

import java.io.File;

public class MapBuilder {

    public MapBuilder(){

    }

    public Map build(){
        File dataFolder = new File("C:\\Projects\\Java\\JourneyTogether\\run\\journeymap\\data\\sp\\New World");
        MapData data = new MapData(dataFolder);

        return new Map(data);
    }
}
