package com.springboot.repository;
import com.springboot.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    // Spring creates SQL from method name!
    Optional<Player> findByPlayer_name(String player_name);

    List<Player> findByPlayer_nameContainingIgnoreCase(String player_name);

    boolean existsByPlayer_name(String player_name);
    
}