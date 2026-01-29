package org.sigmaplex.journeytogether;

import org.junit.jupiter.api.*;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.sigmaplex.journeytogether.SyncServer.HELLO;

class SyncServerTest {
    static SyncServer server;
    @BeforeAll
    static void setup() {
        server = new SyncServer();
    }

    @Test
    void testInit() {
        try {
            URL url = new URL(String.format("http://%s:%s/", SyncServer.IP, SyncServer.PORT));
            HttpURLConnection con = (HttpURLConnection)url.openConnection();
            assertEquals(200, con.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }


    @Test
    void testTokenExpected() {
        try {
            URL url = new URL(String.format("http://%s:%s/someEndpoint", SyncServer.IP, SyncServer.PORT));
            HttpURLConnection con = (HttpURLConnection)url.openConnection();

            assertEquals(401, con.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    void testTokenPassable() {
        try {
            String token = UUID.randomUUID().toString();
            URL url = new URL(String.format("http://%s:%s/someEndpoint", SyncServer.IP, SyncServer.PORT));
            HttpURLConnection con = (HttpURLConnection)url.openConnection();
            con.addRequestProperty("Authorization", "Bearer " + token);
            assertNotEquals(401, con.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

}