package org.sigmaplex.journeytogether.map;

import java.io.*;
import java.nio.file.FileSystems;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class MapData {
    public final int COMPRESSION_LEVEL = 6;
    private final HashMap<String, HashMap<String, File[]>> mapData = new HashMap<>();
    File root;

    MapData(File folder) {
        root = folder;
        for (File dimension : Objects.requireNonNull(folder.listFiles(File::isDirectory))) {
            if (dimension.getName().endsWith("waypoints")) continue;
            String dimensionKey = dimension.getName();
            HashMap<String, File[]> dimensionData = new HashMap<>();

            for (File topology : Objects.requireNonNull(dimension.listFiles(File::isDirectory))) {
                if (topology.getName().endsWith("cache")) continue;
                String topologyKey = topology.getName();

                File[] images = Arrays.stream(Objects.requireNonNull(topology.listFiles(File::isFile))).filter(f -> f.getName().endsWith(".png")).toArray(File[]::new);
                dimensionData.put(topologyKey, images);
            }
            mapData.put(dimensionKey, dimensionData);
        }
    }


    public File compress() {
        try {
            File tempFile = File.createTempFile("journeytogether-mapdata-", ".zip");
            tempFile.deleteOnExit();
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(tempFile))) {
                zos.setLevel(COMPRESSION_LEVEL);
                for (String dimensionKey : mapData.keySet()) {
                    HashMap<String, File[]> dimensionData = mapData.get(dimensionKey);
                    for (String topologyKey : dimensionData.keySet()) {
                        File[] images = dimensionData.get(topologyKey);
                        for (File image : images) {
                            String path = image.getAbsolutePath()
                                    .replace(root.getAbsolutePath(), "")
                                    .replaceFirst(Pattern.quote(FileSystems.getDefault().getSeparator()), "");
                            System.out.println(path);
                            zos.putNextEntry(new ZipEntry(path));
                            try (FileInputStream imageData = new FileInputStream(image)) {
                                zos.write(imageData.readAllBytes());
                            }
                        }
                    }
                }
                zos.finish();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return tempFile;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public HashMap<String, HashMap<String, File[]>> getMapData() {
        return mapData;
    }


    public void dump() {
        mapData.forEach((dimension, topologies) -> {
            System.out.println(dimension);
            topologies.forEach((topology, files) -> {
                System.out.println("  _ " + topology);
                for (File f : files) {
                    System.out.println("     _ " + f.getName());
                }
            });
        });
    }

}
