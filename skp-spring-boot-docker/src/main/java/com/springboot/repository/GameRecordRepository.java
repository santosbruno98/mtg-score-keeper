package com.springboot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.model.GameRecord;

@Repository
public interface GameRecordRepository extends JpaRepository<GameRecord, Long> {
    
    // Custom query: find all games a player participated in
    @Query("SELECT game FROM GameRecord game WHERE game.player1.id = :playerId OR game.player2.id = :playerId")
    List<GameRecord> findByPlayerId(@Param("playerId") Long playerId);

    List<GameRecord> findByWinnerId(Long winnerId);

    // Count wins
    @Query("SELECT COUNT(game) FROM GameRecord game WHERE game.winner.id = :playerId")
    Long countWinsByPlayerId(@Param("playerId") Long playerId);
}
