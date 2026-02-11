package org.sigmaplex.journeytogether.networking;

public class SyncAuthenticator implements CredentialValidator {

    // TODO: Actually look stuff up.
    @Override
    public boolean isValid(String username, String password) {
        return true;
    }
}
