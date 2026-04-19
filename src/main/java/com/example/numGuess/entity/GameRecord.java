package com.example.numGuess.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "game_records")
public class GameRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    
    @Column(name = "guess_count")
    private Integer guessCount;
    
    @Column(name = "play_time")
    private LocalDateTime playTime;
}