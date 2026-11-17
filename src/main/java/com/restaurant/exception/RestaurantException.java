package com.restaurant.exception;

/**
 * Base exception of the restaurant domain.
 * Unchecked: these errors are caused by invalid use of the API (wrong id, bad quantity...),
 * so callers are not forced to catch them everywhere.
 */
public class RestaurantException extends RuntimeException {

    public RestaurantException(String message) {
        super(message);
    }
}
