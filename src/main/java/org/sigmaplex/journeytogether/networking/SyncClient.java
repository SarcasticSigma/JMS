package org.sigmaplex.journeytogether.networking;

// Handles communication with the HTTP SyncServer

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import org.sigmaplex.journeytogether.map.MapBuilder;
import org.slf4j.Logger;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static net.minecraftforge.fml.loading.FMLEnvironment.dist;

public class SyncClient {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final InetSocketAddress serverSocketAddress;

    public SyncClient(InetSocketAddress ipAddress) {
        this.serverSocketAddress = ipAddress;
    }

    public boolean clientNeedsSync(String token) {
        if(dist.isDedicatedServer()){
            throw new RuntimeException("This method cannot be invoked on the server.");
        }
        Path mapPath = Path.of("journeymap/data/mp/A~Minecraft~Server_c6a829c1~928f~45a0~a52e~68bda94435e5");
        MapBuilder.setDataPath(mapPath.toFile());


        // This is not a secure app so this is fine.
        String endpoint = String.format("http://%s:%s/hash/", this.serverSocketAddress.getHostName(), this.serverSocketAddress.getPort());

        LOGGER.debug("Trying endpoint {}", endpoint);
        try {
            URL url = new URL(endpoint);
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setRequestMethod("GET");
            // We're on HTTP so this ain't secure bby. Using authorization+bearer because... fun?
            c.addRequestProperty("Authorization", "Bearer " + token);

            try (InputStream is = c.getInputStream()) {
                String jsonData = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject response = JsonParser.parseString(jsonData).getAsJsonObject();
                String clientHash = new MapBuilder().build().getHash();
                String hashServer = response.get("hash").getAsString();

                if (!Objects.equals(hashServer, clientHash)) {
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }


        return false;
    }


    public void syncData(String token) {
        // Read client's map data from file system, zips it, and sends it to the server.
        // POST /token/map {CLIENT_MAP_DATA}
        String endpoint = String.format("http://%s:%s/map/", this.serverSocketAddress.getHostName(), this.serverSocketAddress.getPort());
        try {
            URL url = new URL(endpoint);
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setRequestMethod("POST");
            // We're on HTTP so this ain't secure bby. Using authorization+bearer because... fun?
            c.addRequestProperty("Authorization", "Bearer " + token);
            c.setDoOutput(true);

            // Send the client's map
            GZIPOutputStream os = new GZIPOutputStream(c.getOutputStream());
            os.write(new MapBuilder().build().getBytes());

            // Read the server's map response
            GZIPInputStream is = new GZIPInputStream(c.getInputStream());

            // Write the new map to the client
            File recievedFile = new File("/receivedFile");
            try (FileOutputStream fos = new FileOutputStream(recievedFile)) {
                fos.write(is.readAllBytes());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        // Overwrite client data with retrieved map data.
    }
}
