# MTG Score Keeper - Spring Boot + Angular Learning Guide

## Table of Contents
1. [Project Overview](#1-project-overview)
2. [Spring Boot Fundamentals](#2-spring-boot-fundamentals)
3. [Docker Setup (No Java Installation)](#3-docker-setup)
4. [Database Design](#4-database-design)
5. [Step-by-Step Implementation](#5-step-by-step-implementation)
6. [API Endpoints Reference](#6-api-endpoints-reference)
7. [Angular Frontend (Later)](#7-angular-frontend)

---

## 1. Project Overview

### Your Requirements
| Feature | Description |
|---------|-------------|
| **Admin Backoffice** | Add/manage players, cards, decks |
| **Public View** | View records, search players, see MTG history |
| **Database** | Local PostgreSQL |
| **Environment** | Docker (no local Java) |

### Tech Stack
- **Backend**: Spring Boot 2.7.3 (Java 8)
- **Database**: PostgreSQL 15
- **Frontend**: Angular (later)
- **Containerization**: Docker + Docker Compose

### Your Cloned Project Structure
```
skp-spring-boot-docker/
├── pom.xml                    # Maven dependencies
├── dockerfile                 # Docker image config
├── mvnw / mvnw.cmd           # Maven wrapper (no local Maven needed)
└── src/main/java/com/springboot/docker/
    ├── SpringBootDockerApplication.java    # Entry point
    └── controller/
        └── SpringBootDockerController.java # Example REST controller
```

---

## 2. Spring Boot Fundamentals

### What is Spring Boot?
A framework that simplifies Java web development. It auto-configures most things so you can focus on business logic.

### The 3-Layer Architecture
```
┌─────────────────────────────────────┐
│         CONTROLLER LAYER            │  Handles HTTP requests
│         (@RestController)           │  Routes: GET, POST, PUT, DELETE
├─────────────────────────────────────┤
│          SERVICE LAYER              │  Business logic
│           (@Service)                │  Validation, calculations
├─────────────────────────────────────┤
│         REPOSITORY LAYER            │  Database access
│          (@Repository)              │  CRUD operations
├─────────────────────────────────────┤
│            DATABASE                 │  PostgreSQL
└─────────────────────────────────────┘
```

### Key Annotations Cheat Sheet
| Annotation | Purpose | Example |
|------------|---------|---------|
| `@SpringBootApplication` | Main entry point | On your main class |
| `@RestController` | REST API controller | Handles HTTP requests |
| `@Service` | Business logic class | Contains your logic |
| `@Repository` | Database access | Talks to database |
| `@Entity` | Database table | Maps class to table |
| `@Autowired` | Dependency injection | Spring creates objects for you |

### REST API Basics
| HTTP Method | Purpose | Example |
|-------------|---------|---------|
| `GET` | Read data | Get all players |
| `POST` | Create data | Add new player |
| `PUT` | Update data | Edit player info |
| `DELETE` | Remove data | Delete player |

### Dependency Injection (The Spring Way)
```java
// DON'T do this (manual creation)
PlayerService service = new PlayerService();

// DO this (Spring injects it automatically)
@Autowired
private PlayerService service;
```

---

## 3. Docker Setup

### Architecture
```
┌──────────────────────────────────────────────────┐
│                 Docker Network                    │
│  ┌─────────────┐          ┌─────────────┐       │
│  │ Spring Boot │  ──────> │ PostgreSQL  │       │
│  │   :8080     │          │   :5432     │       │
│  └─────────────┘          └─────────────┘       │
└──────────────────────────────────────────────────┘
```

### Step 3.1: Create docker-compose.yml
Create this file in `c:\Users\santo\Documents\java\`:

```yaml
version: '3.8'

services:
  # PostgreSQL Database
  postgres:
    image: postgres:15-alpine
    container_name: mtg-database
    environment:
      POSTGRES_DB: mtg_scorekeeper
      POSTGRES_USER: mtg_user
      POSTGRES_PASSWORD: mtg_password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - mtg-network

  # Spring Boot Backend
  backend:
    build:
      context: ./skp-spring-boot-docker
      dockerfile: dockerfile
    container_name: mtg-backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/mtg_scorekeeper
      SPRING_DATASOURCE_USERNAME: mtg_user
      SPRING_DATASOURCE_PASSWORD: mtg_password
    depends_on:
      - postgres
    networks:
      - mtg-network

volumes:
  postgres_data:

networks:
  mtg-network:
    driver: bridge
```

### Step 3.2: Update the Dockerfile
Replace content of `skp-spring-boot-docker/dockerfile`:

```dockerfile
# Stage 1: Build (uses Maven container - no local Java needed!)
FROM maven:3.8.6-openjdk-8-slim AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run (lightweight runtime image)
FROM openjdk:8-jdk-alpine
VOLUME /tmp
COPY --from=builder /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Docker Commands Reference
```bash
# Build and start all containers
docker-compose up --build

# Run in background
docker-compose up -d --build

# View logs
docker-compose logs -f backend

# Stop everything
docker-compose down

# Stop and DELETE all data
docker-compose down -v

# Rebuild just the backend
docker-compose up --build backend

# Access PostgreSQL shell
docker exec -it mtg-database psql -U mtg_user -d mtg_scorekeeper
```

---

## 4. Database Design

### Entity Relationship Diagram
```
┌──────────────┐       ┌──────────────┐       ┌──────────────┐
│    Player    │       │     Deck     │       │     Card     │
├──────────────┤       ├──────────────┤       ├──────────────┤
│ id (PK)      │──┐    │ id (PK)      │    ┌──│ id (PK)      │
│ username     │  │    │ name         │    │  │ name         │
│ email        │  └───<│ player_id(FK)│    │  │ mana_cost    │
│ is_admin     │       │ format       │    │  │ card_type    │
│ created_at   │       │ created_at   │    │  │ rarity       │
└──────────────┘       └──────┬───────┘    │  └──────────────┘
       │                      │            │
       │               deck_cards (join)───┘
       │               │ deck_id (FK)
       │               │ card_id (FK)
       │               │ quantity
       ▼
┌─────────────────────────────────────────┐
│              GameRecord                  │
├─────────────────────────────────────────┤
│ id (PK)                                 │
│ player1_id (FK)                         │
│ player2_id (FK)                         │
│ deck1_id (FK)                           │
│ deck2_id (FK)                           │
│ winner_id (FK)  ← null if draw          │
│ played_at                               │
│ notes                                   │
└─────────────────────────────────────────┘
```

---

## 5. Step-by-Step Implementation

### Phase 1: Project Configuration

#### Step 1.1: Update pom.xml
Add these inside `<dependencies>`:

```xml
<!-- PostgreSQL Driver -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Spring Data JPA (Database ORM) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

#### Step 1.2: Update application.properties
Replace `src/main/resources/application.properties`:

```properties
# Application
spring.application.name=mtg-scorekeeper
server.port=8080
server.servlet.context-path=/api

# PostgreSQL (uses env vars from Docker, with localhost fallback)
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/mtg_scorekeeper}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:mtg_user}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:mtg_password}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

**What `ddl-auto=update` means**: Spring auto-creates/updates tables based on your Entity classes.

---

### Phase 2: Create Entities (Database Tables)

Create folder: `src/main/java/com/springboot/docker/model/`

#### Step 2.1: Player.java
```java
package com.springboot.docker.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username is required")
    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true)
    private String email;

    @Column(name = "is_admin")
    private boolean isAdmin = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // === GETTERS AND SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean admin) { isAdmin = admin; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
```

#### Step 2.2: Card.java
```java
package com.springboot.docker.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Card name is required")
    @Column(nullable = false)
    private String name;

    @Column(name = "mana_cost")
    private String manaCost;

    @Column(name = "card_type")
    private String cardType;  // Creature, Instant, Sorcery, etc.

    private String rarity;    // Common, Uncommon, Rare, Mythic

    // === GETTERS AND SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getManaCost() { return manaCost; }
    public void setManaCost(String manaCost) { this.manaCost = manaCost; }

    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }

    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }
}
```

#### Step 2.3: Deck.java
```java
package com.springboot.docker.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "decks")
public class Deck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Deck name is required")
    @Column(nullable = false)
    private String name;

    private String format;  // Standard, Modern, Commander, etc.

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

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
}
```

#### Step 2.4: GameRecord.java
```java
package com.springboot.docker.model;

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
    @JoinColumn(name = "deck1_id")
    private Deck deck1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deck2_id")
    private Deck deck2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private Player winner;  // null = draw

    @Column(name = "played_at")
    private LocalDateTime playedAt;

    private String notes;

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

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
```

---

### Phase 3: Create Repositories (Database Access)

Create folder: `src/main/java/com/springboot/docker/repository/`

Spring auto-implements these interfaces - you just declare what you need!

#### Step 3.1: PlayerRepository.java
```java
package com.springboot.docker.repository;

import com.springboot.docker.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    // Spring creates SQL from method name!
    Optional<Player> findByUsername(String username);

    List<Player> findByUsernameContainingIgnoreCase(String username);

    boolean existsByUsername(String username);
}
```

#### Step 3.2: CardRepository.java
```java
package com.springboot.docker.repository;

import com.springboot.docker.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByNameContainingIgnoreCase(String name);

    List<Card> findByCardType(String cardType);
}
```

#### Step 3.3: DeckRepository.java
```java
package com.springboot.docker.repository;

import com.springboot.docker.model.Deck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeckRepository extends JpaRepository<Deck, Long> {

    List<Deck> findByPlayerId(Long playerId);

    List<Deck> findByFormat(String format);
}
```

#### Step 3.4: GameRecordRepository.java
```java
package com.springboot.docker.repository;

import com.springboot.docker.model.GameRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GameRecordRepository extends JpaRepository<GameRecord, Long> {

    // Custom query: find all games a player participated in
    @Query("SELECT g FROM GameRecord g WHERE g.player1.id = :playerId OR g.player2.id = :playerId")
    List<GameRecord> findByPlayerId(@Param("playerId") Long playerId);

    List<GameRecord> findByWinnerId(Long winnerId);

    // Count wins
    @Query("SELECT COUNT(g) FROM GameRecord g WHERE g.winner.id = :playerId")
    Long countWinsByPlayerId(@Param("playerId") Long playerId);
}
```

---

### Phase 4: Create Services (Business Logic)

Create folder: `src/main/java/com/springboot/docker/service/`

#### Step 4.1: PlayerService.java
```java
package com.springboot.docker.service;

import com.springboot.docker.model.Player;
import com.springboot.docker.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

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

    public List<Player> searchPlayers(String username) {
        return playerRepository.findByUsernameContainingIgnoreCase(username);
    }

    public Player createPlayer(Player player) {
        if (playerRepository.existsByUsername(player.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        return playerRepository.save(player);
    }

    public Player updatePlayer(Long id, Player details) {
        Player player = playerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Player not found"));

        player.setUsername(details.getUsername());
        player.setEmail(details.getEmail());
        return playerRepository.save(player);
    }

    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }
}
```

*(Create similar services for Card, Deck, GameRecord)*

---

### Phase 5: Create Controllers (REST API)

#### Step 5.1: PlayerController.java
```java
package com.springboot.docker.controller;

import com.springboot.docker.model.Player;
import com.springboot.docker.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/players")
@CrossOrigin(origins = "*")  // Allow Angular later
public class PlayerController {

    @Autowired
    private PlayerService playerService;

    // GET /api/players
    @GetMapping
    public List<Player> getAllPlayers() {
        return playerService.getAllPlayers();
    }

    // GET /api/players/123
    @GetMapping("/{id}")
    public ResponseEntity<Player> getPlayerById(@PathVariable Long id) {
        return playerService.getPlayerById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/players/search?username=john
    @GetMapping("/search")
    public List<Player> searchPlayers(@RequestParam String username) {
        return playerService.searchPlayers(username);
    }

    // POST /api/players (Admin)
    @PostMapping
    public ResponseEntity<Player> createPlayer(@Valid @RequestBody Player player) {
        Player created = playerService.createPlayer(player);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/players/123 (Admin)
    @PutMapping("/{id}")
    public ResponseEntity<Player> updatePlayer(
            @PathVariable Long id,
            @Valid @RequestBody Player player) {
        return ResponseEntity.ok(playerService.updatePlayer(id, player));
    }

    // DELETE /api/players/123 (Admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlayer(@PathVariable Long id) {
        playerService.deletePlayer(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## 6. API Endpoints Reference

Once implemented, your API will have:

### Players
| Method | URL | Description | Access |
|--------|-----|-------------|--------|
| GET | `/api/players` | List all players | Public |
| GET | `/api/players/{id}` | Get player by ID | Public |
| GET | `/api/players/search?username=x` | Search players | Public |
| POST | `/api/players` | Create player | Admin |
| PUT | `/api/players/{id}` | Update player | Admin |
| DELETE | `/api/players/{id}` | Delete player | Admin |

### Cards
| Method | URL | Description | Access |
|--------|-----|-------------|--------|
| GET | `/api/cards` | List all cards | Public |
| GET | `/api/cards/{id}` | Get card by ID | Public |
| GET | `/api/cards/search?name=x` | Search cards | Public |
| POST | `/api/cards` | Create card | Admin |
| DELETE | `/api/cards/{id}` | Delete card | Admin |

### Decks
| Method | URL | Description | Access |
|--------|-----|-------------|--------|
| GET | `/api/decks` | List all decks | Public |
| GET | `/api/decks/player/{id}` | Get player's decks | Public |
| POST | `/api/decks` | Create deck | Admin |
| DELETE | `/api/decks/{id}` | Delete deck | Admin |

### Game Records
| Method | URL | Description | Access |
|--------|-----|-------------|--------|
| GET | `/api/records` | List all records | Public |
| GET | `/api/records/player/{id}` | Get player's history | Public |
| POST | `/api/records` | Create record | Admin |

---

## 7. Angular Frontend

*(To be expanded when you're ready)*

### Quick Setup with Docker
```yaml
# Add to docker-compose.yml later
frontend:
  image: node:18-alpine
  container_name: mtg-frontend
  working_dir: /app
  volumes:
    - ./frontend:/app
  ports:
    - "4200:4200"
  command: sh -c "npm install && npm start"
```

---

## Implementation Checklist

### Phase 1: Setup
- [ ] Create `docker-compose.yml` in project root
- [ ] Update `dockerfile` for multi-stage build
- [ ] Add dependencies to `pom.xml`
- [ ] Update `application.properties`
- [ ] Test: `docker-compose up --build`

### Phase 2: Entities
- [ ] Create `model/` folder
- [ ] Create `Player.java`
- [ ] Create `Card.java`
- [ ] Create `Deck.java`
- [ ] Create `GameRecord.java`
- [ ] Test: tables should auto-create

### Phase 3: Repositories
- [ ] Create `repository/` folder
- [ ] Create all 4 repository interfaces

### Phase 4: Services
- [ ] Create `service/` folder
- [ ] Create `PlayerService.java`
- [ ] Create `CardService.java`
- [ ] Create `DeckService.java`
- [ ] Create `GameRecordService.java`

### Phase 5: Controllers
- [ ] Create `PlayerController.java`
- [ ] Create `CardController.java`
- [ ] Create `DeckController.java`
- [ ] Create `GameRecordController.java`
- [ ] Test all endpoints with curl/Postman

### Phase 6: Angular (Later)
- [ ] Set up Angular project
- [ ] Create services to call API
- [ ] Build components

---

## Quick Test Commands

```bash
# Start everything
docker-compose up --build

# Test API (in another terminal)
curl http://localhost:8080/api/players

# Create a player
curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"username": "PlayerOne", "email": "player@test.com"}'

# Search players
curl "http://localhost:8080/api/players/search?username=player"
```

---

## Ask Me About...

When you need help, ask me for:
- Code explanations for any snippet
- How to implement a specific feature
- Debugging help
- Best practices
- Angular component examples

Happy coding!
