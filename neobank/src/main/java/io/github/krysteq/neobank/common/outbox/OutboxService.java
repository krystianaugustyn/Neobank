package io.github.krysteq.neobank.common.outbox;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Service
public class OutboxService {

    private final ObjectMapper objectMapper;

    private final OutboxEventRepository outboxEventRepository;

    public OutboxService(
            ObjectMapper objectMapper,
            OutboxEventRepository outboxEventRepository
    ) {
        this.objectMapper = objectMapper;
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String aggregateType, UUID aggregateId, String eventType, Object payload) {

        String json = objectMapper.writeValueAsString(payload);

        OutboxEvent outboxEvent = new OutboxEvent(
                aggregateType,
                aggregateId,
                eventType,
                json
        );

        outboxEventRepository.save(outboxEvent);
    }
}
