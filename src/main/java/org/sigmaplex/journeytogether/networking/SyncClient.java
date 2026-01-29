package org.sigmaplex.journeytogether.networking;

// Handles communication with the HTTP SyncServer

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.sigmaplex.journeytogether.map.MapBuilder;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SyncClient {
    public static boolean clientNeedsSync(String token) {
        // This is not a secure app so this is fine.
        String endpoint = String.format("http://%s:%s/mapHash", SyncServer.IP, SyncServer.PORT);

        try{
            URL url = new URL(endpoint);
            HttpURLConnection c = (HttpURLConnection)url.openConnection();
            c.setRequestMethod("GET");
//            We're on HTTP so this ain't secure bby. Using authorization+bearer because... fun?
            c.addRequestProperty("Authorization", "Bearer " + token);


            try(InputStream is = c.getInputStream()){
                String jsonData = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                JsonParser parser = new JsonParser();
                JsonObject response = parser.parse(jsonData).getAsJsonObject();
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


    public static void syncData(String token) {
        // Read client's map data from file system, zips it, and sends it to the server.
        // POST /token/map {CLIENT_MAP_DATA}
        // Overwrite client data with retrieved map data.
    }
}
