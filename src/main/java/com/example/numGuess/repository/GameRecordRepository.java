package com.example.numGuess.repository;

import com.example.numGuess.entity.GameRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface GameRecordRepository extends JpaRepository<GameRecord, Long> {
    List<GameRecord> findByUsernameOrderByPlayTimeDesc(String username);

    @Transactional
    void deleteByUsername(String username);
}