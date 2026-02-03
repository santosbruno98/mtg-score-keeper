package com.springboot.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.model.GameRecord;
import com.springboot.repository.GameRecordRepository;

@Service
public class GameRecordService {

    @Autowired
    private GameRecordRepository gameRecordRepository;

    public List<GameRecord> getAllGameRecords() {
        return gameRecordRepository.findAll();
    }

    public List<GameRecord> getGameRecordsByPlayerId(Long id) {
        return gameRecordRepository.findByPlayerId(id);
    }

    public GameRecord createGameRecord(GameRecord gameRecord) {
        if (gameRecordRepository.existsById(gameRecord.getId())) {
            throw new RuntimeException("GameRecord already exists");
        }
        return gameRecordRepository.save(gameRecord);
    }
    public void saveGameRecord(GameRecord gameRecord) {
        gameRecordRepository.save(gameRecord);
    }

}
