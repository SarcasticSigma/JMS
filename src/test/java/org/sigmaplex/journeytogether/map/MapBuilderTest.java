package org.sigmaplex.journeytogether.map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class MapBuilderTest {
    @BeforeAll
    static void setUp() {
        MapBuilder.setDataPath(new File("C:\\Projects\\Java\\JourneyTogether\\run\\journeymap\\data\\sp\\New World"));
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void build() {
        new MapBuilder().build();
    }

    @Test
    void compress() {
        Map m = new MapBuilder().build();
        MapData dat = m.getData();
        dat.compress();
    }

    @Test
    void hash() {
        Map m = new MapBuilder().build();
        MapData dat = m.getData();
        System.out.println(dat.getHash());
    }
}