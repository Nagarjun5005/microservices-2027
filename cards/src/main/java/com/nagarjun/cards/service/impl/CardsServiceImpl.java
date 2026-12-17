package com.nagarjun.cards.service.impl;

import com.nagarjun.cards.constants.CardsConstants;
import com.nagarjun.cards.dto.CardsDto;
import com.nagarjun.cards.entity.Cards;
import com.nagarjun.cards.exception.CardAlreadyExistsException;
import com.nagarjun.cards.exception.ResourceNotFoundException;
import com.nagarjun.cards.mapper.CardsMapper;
import com.nagarjun.cards.repository.CardsRepository;
import com.nagarjun.cards.service.CardsService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
public class CardsServiceImpl implements CardsService {

    private final CardsRepository cardsRepository;

    /** One card per mobile number: refuses if the customer already has one. */
    @Override
    @Transactional
    public void createCard(String mobileNumber) {
        cardsRepository.findByMobileNumber(mobileNumber)
                .ifPresent(existing -> {
                    throw new CardAlreadyExistsException(
                            "Card already registered with the given mobile number " + mobileNumber);
                });
        cardsRepository.save(createNewCard(mobileNumber));
    }

    @Override
    public CardsDto fetchCard(String mobileNumber) {
        Cards cards = cardsRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "mobileNumber", mobileNumber));
        return CardsMapper.mapToCardsDto(cards, new CardsDto());
    }

    /**
     * Card number is the key and never changes. Available amount is recomputed
     * from the limit and the amount used, so the two can't disagree.
     */
    @Override
    @Transactional
    public boolean updateCard(CardsDto cardsDto) {
        Cards cards = cardsRepository.findByCardNumber(cardsDto.getCardNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Card", "cardNumber", cardsDto.getCardNumber()));

        // A new mobile number must not already have another card
        cardsRepository.findByMobileNumber(cardsDto.getMobileNumber())
                .filter(other -> !other.getCardId().equals(cards.getCardId()))
                .ifPresent(other -> {
                    throw new CardAlreadyExistsException(
                            "Card already registered with the given mobile number " + cardsDto.getMobileNumber());
                });

        if (cardsDto.getAmountUsed() > cardsDto.getTotalLimit()) {
            return false;
        }

        CardsMapper.mapToCards(cardsDto, cards);
        cards.setAvailableAmount(cards.getTotalLimit() - cards.getAmountUsed());
        cardsRepository.save(cards);
        return true;
    }

    @Override
    @Transactional
    public boolean deleteCard(String mobileNumber) {
        Cards cards = cardsRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "mobileNumber", mobileNumber));
        cardsRepository.deleteById(cards.getCardId());
        return true;
    }

    /** A credit card with the default limit, nothing spent yet, and a random unused 12-digit number. */
    private Cards createNewCard(String mobileNumber) {
        Cards newCard = new Cards();
        newCard.setMobileNumber(mobileNumber);
        newCard.setCardNumber(generateCardNumber());
        newCard.setCardType(CardsConstants.CREDIT_CARD);
        newCard.setTotalLimit(CardsConstants.NEW_CARD_LIMIT);
        newCard.setAmountUsed(0);
        newCard.setAvailableAmount(CardsConstants.NEW_CARD_LIMIT);
        return newCard;
    }

    /** Random number from 100000000000 to 999999999999, retried until unused. */
    private String generateCardNumber() {
        String cardNumber;
        do {
            cardNumber = Long.toString(
                    ThreadLocalRandom.current().nextLong(100_000_000_000L, 1_000_000_000_000L));
        } while (cardsRepository.existsByCardNumber(cardNumber));
        return cardNumber;
    }
}
