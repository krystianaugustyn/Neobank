package io.github.krysteq.neobank.fx.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, UUID> {

    Optional<ExchangeRate> findByBaseCurrencyAndQuoteCurrency(
            String baseCurrency,
            String quoteCurrency
    );
}
