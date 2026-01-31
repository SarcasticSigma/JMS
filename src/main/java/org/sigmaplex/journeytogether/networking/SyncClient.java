package org.sigmaplex.journeytogether.networking;

// Handles communication with the HTTP SyncServer

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.sigmaplex.journeytogether.map.MapBuilder;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SyncClient {
    private final InetSocketAddress serverSocketAddress;
    public SyncClient(String ipAddress) {
        int port = SyncServer.PORT;
        this.serverSocketAddress = new InetSocketAddress(ipAddress, port);
    }

    public boolean clientNeedsSync(String token) {
        // This is not a secure app so this is fine.
        String endpoint = String.format("http://%s/hash/", this.serverSocketAddress);

        try{
            URL url = new URL(endpoint);
            HttpURLConnection c = (HttpURLConnection)url.openConnection();
            c.setRequestMethod("GET");
//            We're on HTTP so this ain't secure bby. Using authorization+bearer because... fun?
            c.addRequestProperty("Authorization", "Bearer " + token);


            try(InputStream is = c.getInputStream()){
                String jsonData = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject response = JsonParser.parseString(jsonData).getAsJsonObject();
                String hash = null;
                String clientHash = new MapBuilder().build().getHash();
                if(response.get("status").getAsBoolean()){
                   hash = response.get("serverHash").getAsString();
                }

                if(hash == clientHash){
                    return false;
                }
            }

        }catch(Exception e){
            return false;
        }


        return false;
    }


    public void syncData(String token) {
        // Read client's map data from file system, zips it, and sends it to the server.
        // POST /token/map {CLIENT_MAP_DATA}
        // Overwrite client data with retrieved map data.
    }
}
