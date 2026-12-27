package com.pujitha.tomato.exception;

public class OfferExpiredException extends IllegalStateException {

    public OfferExpiredException(String message) {
        super(message);
    }
}