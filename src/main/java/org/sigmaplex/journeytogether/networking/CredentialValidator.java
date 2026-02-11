package org.sigmaplex.journeytogether.networking;

@FunctionalInterface
public interface CredentialValidator {
    boolean isValid(String username, String password);
}
