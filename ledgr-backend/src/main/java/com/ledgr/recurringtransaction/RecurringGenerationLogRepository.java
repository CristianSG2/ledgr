package com.ledgr.recurringtransaction;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RecurringGenerationLogRepository extends JpaRepository<RecurringGenerationLog, Long> {

    boolean existsByUserIdAndMonthAndYear(Long userId, int month, int year);
}
