package org.sigmaplex.journeytogether.map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapBuilderTest {

    @BeforeEach
    void setUp() {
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