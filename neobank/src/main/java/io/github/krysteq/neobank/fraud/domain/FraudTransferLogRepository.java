package io.github.krysteq.neobank.fraud.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface FraudTransferLogRepository extends JpaRepository<FraudTransferLog, UUID> {

    @Query("select COALESCE(SUM(l.amount), 0)" +
            " from FraudTransferLog l" +
            " where l.createdAt >= :date " +
            " and l.userId = :id " +
            " and l.currency = :currency")
    BigDecimal sumByUserIdWithCurrencyAndCreatedAtAfter(
            @Param("id") UUID userId,
            @Param("currency") String currency,
            @Param("date") Instant createdAt
    );

    Long countByUserIdAndCreatedAtAfter(UUID userId, Instant createdAt);
}
