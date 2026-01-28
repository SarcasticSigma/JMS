package org.sigmaplex.journeytogether;

// Handles communication with the HTTP SyncServer

import com.ibm.icu.util.Output;
import net.minecraft.client.player.Input;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;

import static org.sigmaplex.journeytogether.SyncServer.PORT;
import static org.sigmaplex.journeytogether.SyncServer.IP;

public class SyncClient {
    public static boolean clientNeedsSync(String token) {
        // This is not a secure app so this is fine.
        String endpoint = String.format("http://%s:%s/%s/mapHash", SyncServer.IP, SyncServer.PORT, token);

        try{
            URL url = new URL(endpoint);
            try(BufferedReader in = new BufferedReader(new InputStreamReader(url.openStream()))){
                StringBuilder json = new StringBuilder();
                while(true){
                    String line = in.readLine();
                    if(line == null) break;
                    json.append(line);
                }

                String jsonData = json.toString();

            }

        }catch(Exception e){
            return false;
        }
        boolean needsSync = ;


        return false;
    }


    public static void syncData(String token) {
        // Read client's map data from file system, zips it, and sends it to the server.
        // POST /token/map {CLIENT_MAP_DATA}
        // Overwrite client data with retrieved map data.
    }
}
