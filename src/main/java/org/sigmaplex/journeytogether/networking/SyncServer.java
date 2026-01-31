package org.sigmaplex.journeytogether.networking;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.jetbrains.annotations.NotNull;
import org.sigmaplex.journeytogether.map.Map;
import org.sigmaplex.journeytogether.map.MapBuilder;
import org.sigmaplex.journeytogether.map.MapMerger;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.List;
import java.util.Objects;


// TODO: Finish this up.
public class SyncServer {
    public static final int PORT = 4444;
    public static final String IP = "127.0.0.1"; // Needs to be config based.
    public static final String HELLO = "JourneyTogether-v1.0.0 Sync Server";

    public SyncServer() {
        try {
            HttpServer server = HttpServer.create();
            server.bind(new InetSocketAddress(IP, PORT), 10);
            server.start();

            server.createContext("/", Routes::root);
        } catch (IOException e) {
            throw new RuntimeException("Failed to start SyncServer!", e);
        }
    }


    private static class Routes {
        public static void root(HttpExchange exchange) throws IOException {
            URI uri = exchange.getRequestURI();

            try {
                if (Objects.equals(uri.toString(), "/")) {
                    exchange.sendResponseHeaders(200, 0);
                    String s = "{\"" + HELLO + "\"}";
                    exchange.getResponseBody().write(s.getBytes());
                } else {
                    List<String> authHeader = exchange.getRequestHeaders().get("Authorization");

                    if (!validateAuthorization(authHeader)) {
                        exchange.sendResponseHeaders(401, -1);
                    } else if (uri.toString().startsWith("/map/")) {
                        mapHandler(exchange);
                    } else if (uri.toString().startsWith("/hash/")) {
                        hashHandler(exchange);
                    } else {
                        exchange.sendResponseHeaders(404, 0);
                    }
                }
            } catch (Exception e) {
                exchange.sendResponseHeaders(500, 0);
                exchange.getResponseBody().write(("500 Internal Server Error").getBytes());
                e.printStackTrace();
            } finally {
                exchange.close();
            }
        }


        private static void hashHandler(@NotNull HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equals("GET")) {
                // Get the hash for the team map
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().write(("{\"hash\": \"teamHash\"}").getBytes());
            } else {
                exchange.sendResponseHeaders(404, 0);
            }
        }


        private static void mapHandler(@NotNull HttpExchange exchange) throws IOException {
            MapBuilder mb = new MapBuilder();
            if (exchange.getRequestMethod().equals("GET")) {
                // Get the team map
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseHeaders().add("Content-Type", "application/gzip");

                Map m = mb.build();
                exchange.getResponseBody().write(m.getBytes());
            } else if (exchange.getRequestMethod().equals("POST")) {
                // Update the team map
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseHeaders().add("Content-Type", "application/gzip");
//                Map clientMap = mb.build(exchange.getRequestBody().readAllBytes());
//                Map serverMap = mb.build();
//                Map authoritativeMap = new MapMerger(serverMap, new Map[]{clientMap}).execute();
//                authoritativeMap.write();
//                exchange.getResponseBody().write(authoritativeMap.getBytes());
            }
        }


        private static boolean validateAuthorization(List<String> header) {
            if (header == null || header.isEmpty() || !header.stream().findFirst().get().startsWith("Bearer")) {
                return false;
            } else {
                // TODO: Lookup token issuance details.
                return true;
            }
        }
    }


}
