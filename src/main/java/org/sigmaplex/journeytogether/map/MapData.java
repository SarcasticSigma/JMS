package org.sigmaplex.journeytogether.map;

import info.journeymap.shaded.ar.com.hjg.pngj.PngReader;
import org.antlr.v4.misc.OrderedHashMap;

import java.io.*;
import java.nio.file.FileSystems;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class MapData {
    public final int COMPRESSION_LEVEL = 6;
    private final OrderedHashMap<String, OrderedHashMap<String, File[]>> mapData = new OrderedHashMap<>();
    File root;

    MapData(File folder) {
        root = folder;
        for (File dimension : Objects.requireNonNull(Arrays.stream(Objects.requireNonNull(folder.listFiles(File::isDirectory))).sorted().toArray(File[]::new))) {
            if (dimension.getName().endsWith("waypoints")) continue;
            String dimensionKey = dimension.getName();
            OrderedHashMap<String, File[]> dimensionData = new OrderedHashMap<>();

            for (File topology : Objects.requireNonNull(Arrays.stream(Objects.requireNonNull(dimension.listFiles(File::isDirectory))).sorted().toArray(File[]::new))) {
                if (topology.getName().endsWith("cache")) continue;
                String topologyKey = topology.getName();

                File[] images = Arrays.stream(Objects.requireNonNull(topology.listFiles(File::isFile))).sorted().filter(f -> f.getName().endsWith(".png")).toArray(File[]::new);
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
                    OrderedHashMap<String, File[]> dimensionData = mapData.get(dimensionKey);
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

    public OrderedHashMap<String, OrderedHashMap<String, File[]>> getMapData() {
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

    public String getHash() {
        try {
            ArrayList<String> digestList = new ArrayList<>();
            mapData.forEach((dimension, topologies) -> {
                topologies.forEach((topology, files) -> {
                    for (File f : files) {
                        PngReader reader = new PngReader(f);
                        reader.prepareSimpleDigestComputation();
                        reader.readRows();
                        digestList.add(reader.getSimpleDigestHex());
                        reader.close();
                    }
                });
            });

            MessageDigest md = MessageDigest.getInstance("MD5");
            System.out.println(digestList.size());
            System.out.println(digestList);
            md.update(digestList.toString().getBytes());

            StringBuilder hash = new StringBuilder();
            for(byte b : md.digest()) {
                hash.append(String.format("%02x", b & 0xFF));
            }
            return hash.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
