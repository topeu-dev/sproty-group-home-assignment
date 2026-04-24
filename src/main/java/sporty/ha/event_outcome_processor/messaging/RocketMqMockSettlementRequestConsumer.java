package sporty.ha.event_outcome_processor.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import sporty.ha.event_outcome_processor.messaging.msg.SettlementRequestMessage;
import sporty.ha.event_outcome_processor.service.SettlementService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RocketMqMockSettlementRequestConsumer {

    private final SettlementService settlementService;

    @EventListener
    public void consume(SettlementRequestMessage settlementRequest) {
        log.info(
                "Consumed settlement request for betId={} eventId={} result={}",
                settlementRequest.betId(),
                settlementRequest.eventId(),
                settlementRequest.betResultStatus()
        );
        settlementService.settle(settlementRequest);
    }
}
