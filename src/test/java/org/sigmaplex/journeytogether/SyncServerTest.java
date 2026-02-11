package org.sigmaplex.journeytogether;

import org.junit.jupiter.api.*;
import org.sigmaplex.journeytogether.networking.SyncServer;

import java.net.*;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SyncServerTest {
    static InetSocketAddress socket;

    @BeforeAll
    static void setup() {
        SyncServer.start((username, password) -> true);
        socket = new InetSocketAddress(SyncServer.IP, SyncServer.PORT);
    }

    @Test
    void testInit() {
        try {
            URL url = new URL(String.format("http://%s:%s/", socket.getHostName(), socket.getPort()));
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.addRequestProperty("Authorization", "Basic dGVzdGluZzp0ZXN0aW5n");

            assertEquals(200, con.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }


    @Test
    void testAuthorizationExists() {
        try {
            URL url = new URL(String.format("http://%s:%s/someEndpoint", socket.getHostName(), socket.getPort()));
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            assertEquals(401, con.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }


    @Test
    void testTokenPassable() {
        try {
            URL url = new URL(String.format("http://%s:%s/someEndpoint", socket.getHostName(), socket.getPort()));
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.addRequestProperty("Authorization", "Basic dGVzdGluZzp0ZXN0aW5n");
            assertNotEquals(401, con.getResponseCode());
            assertNotEquals(500, con.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }


    @Test
    void testServerHash() {
        try {
            String token = UUID.randomUUID().toString();
            URL url = new URL(String.format("http://%s:%s/hash/", socket.getHostName(), socket.getPort()));
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.addRequestProperty("Authorization", "Basic dGVzdGluZzp0ZXN0aW5n");
            assertEquals(200, con.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }


}