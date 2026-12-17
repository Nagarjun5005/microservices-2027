package com.nagarjun.cards.service;

import com.nagarjun.cards.dto.CardsDto;

public interface CardsService {

    /**
     * Issues a new credit card for the customer.
     *
     * @param mobileNumber the customer's mobile number
     */
    void createCard(String mobileNumber);

    /**
     * Fetches the customer's card by mobile number.
     *
     * @param mobileNumber the customer's mobile number
     * @return the card's details
     */
    CardsDto fetchCard(String mobileNumber);

    /**
     * Updates a card. The card is found by {@code cardsDto.cardNumber}.
     *
     * @param cardsDto the new card details
     * @return true if the update was applied
     */
    boolean updateCard(CardsDto cardsDto);

    /**
     * Deletes the customer's card.
     *
     * @param mobileNumber the customer's mobile number
     * @return true once the card is deleted
     */
    boolean deleteCard(String mobileNumber);
}
