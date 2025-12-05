package com.example.invisiblepayments.fingerprint;

public class DuplicateFingerprintException extends RuntimeException {
    public DuplicateFingerprintException(String message) {
        super(message);
    }
}