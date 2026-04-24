package sporty.ha.event_outcome_processor.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import sporty.ha.event_outcome_processor.messaging.msg.SettlementRequestMessage;

@Slf4j
@Component
@RequiredArgsConstructor
public class RocketMqMockSettlementRequestProducer implements SettlementRequestProducer {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void produce(SettlementRequestMessage settlementRequest) {
        log.info(
                "Produce settlement request for betId={} eventId={} result={}",
                settlementRequest.betId(),
                settlementRequest.eventId(),
                settlementRequest.betResultStatus()
        );
        eventPublisher.publishEvent(settlementRequest);
    }
}
