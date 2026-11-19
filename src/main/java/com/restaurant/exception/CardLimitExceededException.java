package com.restaurant.exception;

/** Thrown when the amount is higher than the card's available limit. */
public class CardLimitExceededException extends PaymentException {

    public CardLimitExceededException(String message) {
        super(message);
    }
}
