package io.github.krysteq.neobank.transfers.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    @Query("select t from Transfer t" +
            " where t.fromAccountId in :ids" +
            " or t.toAccountId in :ids " +
            "order by t.createdAt desc")
    Page<Transfer> findForAccounts(@Param("ids") List<UUID> ids, Pageable pageable);

    Optional<Transfer> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
}
