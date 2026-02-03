package com.springboot.model;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;

@Entity
public class Deck {
    private Long id;
    private String name;
    private String format;
    private Player player;
    private LocalDateTime createdAt;
    @OneToMany(mappedBy = "deck")
    @JoinColumn(name = "deck_id")
    private List<Card> cards;

    // === GETTERS AND SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Card> getCards() { return cards; }
    public void setCards(List<Card> cards) { this.cards = cards; }
}
