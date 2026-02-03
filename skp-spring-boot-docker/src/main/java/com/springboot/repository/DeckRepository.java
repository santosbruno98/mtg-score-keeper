package com.springboot.repository;
import com.springboot.model.Deck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeckRepository extends JpaRepository<Deck, Long> {
    List<Deck> findByPlayer_id(Long player_id);
    List<Deck> findByFormat(String format);
    List<Deck> findByNameContainingIgnoreCase(String name);
}
