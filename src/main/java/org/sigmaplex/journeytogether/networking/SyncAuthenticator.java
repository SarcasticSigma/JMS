package org.sigmaplex.journeytogether.networking;

import com.sun.net.httpserver.BasicAuthenticator;
import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

import java.util.Objects;

public class SyncAuthenticator implements CredentialValidator {

    // TODO: Actually look stuff up.
    @Override
    public boolean isValid(String username, String password) {
        return true;
    }
}
