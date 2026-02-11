package org.sigmaplex.journeytogether.map;

//TODO: Remove this class, we just need MapData
import java.io.File;

public class Map {
    private MapData data;

    protected Map(MapData data) {
        this.data = data;
    }

    public String getHash() {
        return this.data.getHash();
    }

    //    Converts the map into gzip bytes
    public byte[] getBytes() {
        return new byte[0];
    }

    //    Adds the map data from the given map into the current map
    public void append(Map m) {
    }
    public MapData getData() {
        return this.data;
    }
//
//    //    Writes the in memory map data to the file system
//    public void write() {
//
//    }
//
//    private File compress() {
//        return new File("");
//    }
////
//    private GZIPOutputStream getCompressed(){
//
//    }

}
