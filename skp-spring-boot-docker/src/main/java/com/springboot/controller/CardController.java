package com.springboot.controller;

import java.util.List;
import com.springboot.model.Card;
import com.springboot.service.CardService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;



@RestController
@RequestMapping("/cards")
@CrossOrigin(origins = "*")  // Allow Angular later
public class CardController {
    @Autowired
    private CardService cardService;
    // GET /api/cards
    @GetMapping
    public List<Card> getAllCards() {
        return cardService.getAllCards();
    }
    
    // GET /api/cards/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Card> getCardById(@PathVariable Long id) {
        return cardService.getCardByIdOptional(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/cards/search?name=x
    @GetMapping("/search")
    public List<Card> searchCards(@RequestParam String name) {
        return cardService.searchCards(name);
    }

    // POST /api/cards
    @PostMapping
    public ResponseEntity<Card> createCard(@Valid @RequestBody Card card) {
        Card created = cardService.createCard(card);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    // DELETE /api/cards/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}
