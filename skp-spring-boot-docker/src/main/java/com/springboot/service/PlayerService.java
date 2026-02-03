package com.springboot.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.model.Player;
import com.springboot.repository.PlayerRepository;

@Service
public class PlayerService {
    
    @Autowired
    private PlayerRepository playerRepository;

    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    public Optional<Player> getPlayerById(Long id) {
        return playerRepository.findById(id);
    }

    public List<Player> searchPlayers(String player_name) {
        return playerRepository.findByPlayer_nameContainingIgnoreCase(player_name);
    }

    public Player createPlayer(Player player) {
        if (playerRepository.existsByPlayer_name(player.getPlayer_name())) {
            throw new RuntimeException("Username already exists");
        }
        return playerRepository.save(player);
    }

    public Player updatePlayer(Long id, Player details) {
        Player player = playerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Player not found"));

        player.setPlayer_name(details.getPlayer_name());
        return playerRepository.save(player);
    }

    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }
}
