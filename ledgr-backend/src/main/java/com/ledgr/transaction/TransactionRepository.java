package com.ledgr.transaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserIdAndDateBetweenOrderByDateDescIdDesc(Long userId, LocalDate start, LocalDate end);

    List<Transaction> findTop5ByUserIdOrderByDateDescIdDesc(Long userId);

    boolean existsByCategoryId(Long categoryId);
}
