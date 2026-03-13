package com.leaguevault.domain.exception;

public class AccountAlreadyExistsException extends RuntimeException {

    public AccountAlreadyExistsException(String summonerName, String tagLine) {
        super("Account '%s#%s' existiert bereits.".formatted(summonerName, tagLine));
    }
}
