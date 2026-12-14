package io.github.krysteq.neobank.fraud;

import io.github.krysteq.neobank.fraud.domain.FraudTransferLog;
import io.github.krysteq.neobank.fraud.domain.FraudTransferLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class FraudService {

    private final FraudTransferLogRepository fraudTransferLogRepository;

    private final FraudProperties fraudProperties;

    public FraudService(
            FraudTransferLogRepository fraudTransferLogRepository,
            FraudProperties fraudProperties
    ) {
        this.fraudTransferLogRepository = fraudTransferLogRepository;
        this.fraudProperties = fraudProperties;
    }

    public void check(UUID userId, BigDecimal amount, String currency) {

        if (amount.compareTo(fraudProperties.maxSingleAmount()) > 0) {
            throw new FraudRejectedException("max single amount!");
        }

        Long dailyTransaction = fraudTransferLogRepository
                .countByUserIdAndCreatedAtAfter(
                        userId, Instant.now().minus(Duration.ofMinutes(1))
                );

        if (dailyTransaction >= fraudProperties.maxTransfersPerMinute()) {
            throw new FraudRejectedException("max transfers per minute!");
        }

        BigDecimal totalDailyAmount = fraudTransferLogRepository
                .sumByUserIdWithCurrencyAndCreatedAtAfter(
                        userId, currency, Instant.now().minus(Duration.ofHours(24))
                );

        if (totalDailyAmount.add(amount).compareTo(fraudProperties.dailyLimit()) > 0) {
            throw new FraudRejectedException("daily limit!");
        }

    }

    @Transactional
    public void record(UUID userId, BigDecimal amount, String currency) {
        FraudTransferLog log = new FraudTransferLog(
                userId,
                amount,
                currency,
                Instant.now()
        );

        fraudTransferLogRepository.save(log);
    }
}
