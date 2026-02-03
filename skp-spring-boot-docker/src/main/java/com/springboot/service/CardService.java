package com.springboot.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.model.Card;
import com.springboot.repository.CardRepository;

@Service
public class CardService {
    
    @Autowired
    private CardRepository cardRepository;

    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    public Optional<Card> getCardByIdOptional(Long id) {
        return cardRepository.findById(id);
    }

    public List<Card> searchCards(String name) {
        return cardRepository.findByNameContainingIgnoreCase(name);
    }

    public Card createCard(Card card) {
        if (cardRepository.existsByName(card.getName())) {
            throw new RuntimeException("Card name already exists");
        }
        return cardRepository.save(card);
    }

    public Card updateCard(Long id, Card details) {
        Card card = cardRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Card not found"));

        card.setName(details.getName());
        return cardRepository.save(card);
    }

    public void deleteCard(Long id) {
        cardRepository.deleteById(id);
    }
}
