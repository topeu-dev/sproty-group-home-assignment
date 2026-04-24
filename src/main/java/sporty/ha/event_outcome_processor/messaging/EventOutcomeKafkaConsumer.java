package sporty.ha.event_outcome_processor.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import sporty.ha.event_outcome_processor.messaging.msg.EventOutcomeMessage;
import sporty.ha.event_outcome_processor.service.BetSettlementService;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventOutcomeKafkaConsumer {

    private final BetSettlementService betSettlementService;

    @KafkaListener(topics = "${app.kafka.topics.event-outcomes}")
    public void consume(EventOutcomeMessage message) {
        int settledBets = betSettlementService.settleBets(message);
        log.info("Consumed event outcome eventId={} settledBets={}", message.eventId(), settledBets);
    }
}
