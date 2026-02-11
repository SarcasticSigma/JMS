package org.sigmaplex.journeytogether.networking;

import com.mojang.logging.LogUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.jetbrains.annotations.NotNull;
import org.sigmaplex.journeytogether.map.Map;
import org.sigmaplex.journeytogether.map.MapBuilder;
import org.sigmaplex.journeytogether.map.MapMerger;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.net.URI;


public class RouteHandler implements HttpHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String HELLO = "JourneyTogether-v1.0.0 Sync Server";


    public void handle(HttpExchange exchange) throws IOException {
        URI uri = exchange.getRequestURI();
        HttpResponse response = new HttpResponse(500);
        try {
            LOGGER.info("{} {}", exchange.getRequestMethod(), uri.getPath());
            switch (uri.getPath()) {
                case "/" -> {
                    String s = "{\"" + HELLO + "\"}";
                    response = new HttpResponse(200, s.getBytes());
                }
                case "/map/" -> response = mapHandler(exchange);
                case "/hash/" -> response = hashHandler(exchange);
                default -> response = new HttpResponse(404);
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            response = new HttpResponse(500);
        } finally {
            long length;
            if (response.hasBody()) {
                length = response.getBody().length;
            } else {
                length = -1;
            }

            exchange.sendResponseHeaders(response.getStatusCode(), length);
            if (response.hasHeaders()) {
                for (HttpHeader header : response.getHeaders()) {
                    exchange.getResponseHeaders().add(header.name(), header.value());
                }
            }

            if (response.hasBody()) {
                exchange.getResponseBody().write(response.getBody());
            }
            exchange.close();
        }
    }


    private HttpResponse hashHandler(@NotNull HttpExchange exchange) {
        LOGGER.debug("Hash handler invoked");
        if (exchange.getRequestMethod().equals("GET")) {
            // Get the hash for the team map
            return new HttpResponse(200, ("{\"hash\": \"teamHash\"}").getBytes());
        } else {
            return new HttpResponse(405);
        }
    }


    private HttpResponse mapHandler(@NotNull HttpExchange exchange) throws IOException {
        LOGGER.debug("Map handler invoked");

        MapBuilder mb = new MapBuilder();
        if (exchange.getRequestMethod().equals("GET")) {
            // Get the team map
            MapBuilder.setDataPath(new File(""));
            Map m = mb.build();
            return new HttpResponse(200, m.getBytes()).addHeader("Content-Type", "application/gzip");
        } else if (exchange.getRequestMethod().equals("POST")) {
            // Update the team map
            Map clientMap = mb.build(exchange.getRequestBody().readAllBytes());
            Map serverMap = mb.build();
            Map authoritativeMap = new MapMerger(serverMap, new Map[]{clientMap}).execute();
            return new HttpResponse(200, authoritativeMap.getBytes()).addHeader("Content-Type", "application/gzip");
        } else {
            return new HttpResponse(405);
        }
    }

}
