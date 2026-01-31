package org.sigmaplex.journeytogether.map;

import org.junit.jupiter.api.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

class MapDataTest {

    private Path tempRoot;
    private final Path resourcesRoot = Paths.get(
            "src", "test", "resources", "mp",
            "A~Minecraft~Server_c6a829c1~928f~45a0~a52e~68bda94435e5"
    );

    @BeforeEach
    void setUp() throws IOException {
        tempRoot = Files.createTempDirectory("mapdata-test");
        copyDir(resourcesRoot, tempRoot);
    }

    @AfterEach
    void tearDown() throws IOException {
        if (tempRoot != null) {
            Files.walk(tempRoot)
                    .map(Path::toFile)
                    .sorted((a, b) -> -a.compareTo(b)) // delete children first
                    .forEach(File::delete);
        }
    }

    private void copyDir(Path source, Path target) throws IOException {
        Files.walk(source).forEach(path -> {
            try {
                Path relative = source.relativize(path);
                Path dest = target.resolve(relative);
                if (Files.isDirectory(path)) {
                    Files.createDirectories(dest);
                } else {
                    Files.copy(path, dest, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    @Test
    void testMapDataConstruction() {
        MapData mapData = new MapData(tempRoot.toFile());

        // Verify some known folder names exist
        assertTrue(mapData.getData().containsKey("overworld"));
        assertTrue(mapData.getData().get("overworld").containsKey("3"));
        assertTrue(mapData.getData().get("overworld").get("3").length > 0);

        // Verify a specific file exists in the structure
        File firstFile = mapData.getData().get("overworld").get("3")[0];
        assertTrue(firstFile.getName().endsWith(".png"));
    }

    @Test
    void testCompressContainsFiles() throws IOException {
        MapData mapData = new MapData(tempRoot.toFile());
        File zipFile = mapData.compress();

        try (ZipFile zip = new ZipFile(zipFile)) {
            assertTrue(zip.stream()
                            .anyMatch(e -> e.getName().endsWith("0,0.png")),
                    "Compressed archive should contain 0,0.png");
        }
    }

    @Test
    void testHashIsDeterministic() {
        MapData mapData1 = new MapData(tempRoot.toFile());
        MapData mapData2 = new MapData(tempRoot.toFile());

        assertEquals(mapData1.getHash(), mapData2.getHash(),
                "Hashes should be identical for identical files");
    }

    @Test
    void testHashChangesWhenFileModified() throws IOException {
        MapData mapData = new MapData(tempRoot.toFile());
        String originalHash = mapData.getHash();

        // Modify one PNG properly
        Path fileToModify = tempRoot.resolve("overworld/3/0,0.png");
        BufferedImage img = ImageIO.read(fileToModify.toFile());
        img.setRGB(0, 0, img.getRGB(0, 0) ^ 0xFFFFFF); // invert first pixel
        ImageIO.write(img, "png", fileToModify.toFile());

        MapData mapDataModified = new MapData(tempRoot.toFile());
        String modifiedHash = mapDataModified.getHash();

        assertNotEquals(originalHash, modifiedHash, "Hash should change if a file is modified");
    }


    @Test
    void testArtifactRestorationHashEquality() {
        try {
            MapData mapData = new MapData(tempRoot.toFile());
            String expectedHash = mapData.getHash();
            assertEquals(expectedHash, new MapData(mapData.getArtifact()).getHash());
        } catch (Exception e) {
            e.printStackTrace();
            fail(e.getMessage());
        }
    }
}
