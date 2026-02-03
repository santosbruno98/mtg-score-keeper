package com.springboot.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.model.GameRecord;
import com.springboot.service.GameRecordService;

@RestController
@RequestMapping("/records")
@CrossOrigin(origins = "*")  // Allow Angular later
public class GameRecordsController {
    @Autowired
    private GameRecordService gameRecordService;

    // GET /api/records
    @GetMapping
    public List<GameRecord> getAllGameRecords() {
        return gameRecordService.getAllGameRecords();
    }

    // GET /api/records/player/{id}
    @GetMapping("/player/{id}")
    public List<GameRecord> getGameRecordsByPlayerId(@PathVariable Long id) {
        return gameRecordService.getGameRecordsByPlayerId(id);
    }

    // POST /api/records
    @PostMapping
    public ResponseEntity<GameRecord> createGameRecord(@Valid @RequestBody GameRecord gameRecord) {
        GameRecord created = gameRecordService.createGameRecord(gameRecord);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
