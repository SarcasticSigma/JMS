package org.sigmaplex.journeytogether.networking;

import com.sun.net.httpserver.BasicAuthenticator;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;


// TODO: Finish this up.
public final class SyncServer {
    public static final int PORT = 4444;
    public static final String IP = "127.0.0.1"; // Needs to be config based.

    private SyncServer(){}


    public static void start(CredentialValidator auth) {
        try {
            HttpServer server = HttpServer.create();
            server.bind(new InetSocketAddress(IP, PORT), 10);
            server.start();

            server.createContext("/", new RouteHandler()).setAuthenticator(new AuthorizationProvider(auth));
        } catch (IOException e) {
            throw new RuntimeException("Failed to start SyncServer!", e);
        }
    }

    public static final class AuthorizationProvider extends BasicAuthenticator {
        private final CredentialValidator validator;

        public AuthorizationProvider(CredentialValidator credentialValidator) {
            super("journeytogether");
            this.validator = credentialValidator;
        }

        @Override
        public boolean checkCredentials(String username, String password) {
            return validator.isValid(username, password);
        }
    }


}
