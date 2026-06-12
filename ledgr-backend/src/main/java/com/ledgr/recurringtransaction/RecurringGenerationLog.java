package com.ledgr.recurringtransaction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * Marks that the recurring transactions of a user were already materialized
 * for a given month, so they are generated at most once.
 */
@Entity
@Table(name = "recurring_generation_logs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "period_month", "period_year"}))
public class RecurringGenerationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "period_month", nullable = false)
    private int month;

    @Column(name = "period_year", nullable = false)
    private int year;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt = Instant.now();

    public RecurringGenerationLog() {
    }

    public RecurringGenerationLog(Long userId, int month, int year) {
        this.userId = userId;
        this.month = month;
        this.year = year;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
