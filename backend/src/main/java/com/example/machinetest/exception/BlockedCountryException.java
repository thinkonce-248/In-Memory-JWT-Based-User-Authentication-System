package com.example.machinetest.exception;

public class BlockedCountryException extends RuntimeException {

    public BlockedCountryException() {
        super("Registration is not available in your country");
    }
}