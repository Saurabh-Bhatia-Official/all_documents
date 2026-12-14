package com.complexinnovators.udgms.auth.service;

public class FirebaseProfileException extends RuntimeException {
    public FirebaseProfileException() {
        super("The Firebase account must include an email address");
    }
}
