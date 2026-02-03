package com.springboot.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;

import com.springboot.model.Card;
import com.springboot.model.Deck;
import com.springboot.repository.CardRepository;
import com.springboot.repository.DeckRepository;

@Service
public class DeckService {
    
    @Autowired
    private DeckRepository deckRepository;

    public List<Deck> getAllDecks() {
        return deckRepository.findAll();
    }

    public Optional<Deck> getDecksById(Long id) {
        return deckRepository.findById(id);
    }

    public List<Deck> searchDecks(String name) {
        return deckRepository.findByNameContainingIgnoreCase(name);
    }

    public Deck createDeck(Deck deck) {
        if (deck.getId() != null) {
            if (deckRepository.existsById(deck.getId())) {
                throw new RuntimeException("Deck name already exists");
            }
            return deckRepository.save(deck);
        }return null;
    }

    // public List<Deck> addCardtoDecks(Long deckId, Collection<Long> cardIds) {
    //     // get the deck, throw exception if not found
    //     Deck deck = deckRepository.findById(deckId)
    //         .orElseThrow(() -> new RuntimeException("Deck not found"));
    //     // get the card decks, try to add to the card to the deck, throw exception if not found
    //     CardRepository cardRepository = new CardRepository();

    //     for (Long cardId : cardIds) {
    //         Card card = cardRepository.findById(cardId)
    //             .orElseThrow(() -> new RuntimeException("Card not found"));

    // }

    public Deck updateDeck(Long id, Deck details) {
        Deck deck = deckRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Deck not found"));

        deck.setName(details.getName());
        return deckRepository.save(deck);
    }

    public void deleteDeck(Long id) {
        deckRepository.deleteById(id);
    }
}
