package com.springboot.repository;
import com.springboot.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByNameContainingIgnoreCase(String name);

    List<Card> findByCard_type(String card_type);

    boolean existsByName(String name);
    

}
