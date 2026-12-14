package com.complexinnovators.udgms.auth.service;

public class FirebaseRegistrationUnavailableException extends RuntimeException {
    public FirebaseRegistrationUnavailableException() {
        super("Firebase could not create the account. Check Firebase Auth configuration and try again.");
    }
}
