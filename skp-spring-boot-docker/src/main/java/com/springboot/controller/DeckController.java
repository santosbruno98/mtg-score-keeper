package com.springboot.controller;

import java.util.List;
import java.util.Optional;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.model.Deck;
import com.springboot.service.DeckService;

@RestController
@RequestMapping("/decks")
@CrossOrigin(origins = "*")  // Allow Angular later
public class DeckController {

    @Autowired
    private DeckService deckService;

    // GET /api/decks
    @GetMapping()
    public List<Deck> getAllDecks() {
        return deckService.getAllDecks();
    }
    
    // GET /api/decks/player/{id}
    @GetMapping("/player/{id}")
    public Optional<Deck> getDecksByPlayerId(@PathVariable Long id) {
        return deckService.getDecksById(id);
    }


    // POST /api/decks
    @PostMapping
    public ResponseEntity<Deck> createDeck(@Valid @RequestBody Deck deck) {
        Deck created = deckService.createDeck(deck);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // DELETE /api/decks/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeck(@PathVariable Long id) {
        deckService.deleteDeck(id);
        return ResponseEntity.noContent().build();
    }
}
