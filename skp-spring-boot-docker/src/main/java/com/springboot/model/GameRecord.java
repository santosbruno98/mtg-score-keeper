package com.springboot.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_records")
public class GameRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player1_id", nullable = false)
    private Player player1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player2_id", nullable = false)
    private Player player2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deck1_id", nullable = false)
    private Deck deck1;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deck2_id", nullable = false)
    private Deck deck2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner1_id") // null = draw
    private Player winner;

    @Column(name = "played_at")
    private LocalDateTime playedAt;
    
    @PrePersist
    protected void onCreate() {
        playedAt = LocalDateTime.now();
    }

    // === GETTERS AND SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Player getPlayer1() { return player1; }
    public void setPlayer1(Player player1) { this.player1 = player1; }

    public Player getPlayer2() { return player2; }
    public void setPlayer2(Player player2) { this.player2 = player2; }

    public Deck getDeck1() { return deck1; }
    public void setDeck1(Deck deck1) { this.deck1 = deck1; }

    public Deck getDeck2() { return deck2; }
    public void setDeck2(Deck deck2) { this.deck2 = deck2; }

    public Player getWinner() { return winner; }
    public void setWinner(Player winner) { this.winner = winner; }

    public LocalDateTime getPlayedAt() { return playedAt; }
    public void setPlayedAt(LocalDateTime playedAt) { this.playedAt = playedAt; }
}
