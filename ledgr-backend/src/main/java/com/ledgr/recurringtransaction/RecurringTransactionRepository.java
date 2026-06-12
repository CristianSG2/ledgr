package com.ledgr.recurringtransaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, Long> {

    List<RecurringTransaction> findByUserIdOrderById(Long userId);

    List<RecurringTransaction> findByUserIdAndActiveTrue(Long userId);

    boolean existsByCategoryId(Long categoryId);
}
