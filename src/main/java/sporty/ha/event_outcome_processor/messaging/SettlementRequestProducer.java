package sporty.ha.event_outcome_processor.messaging;

import sporty.ha.event_outcome_processor.messaging.msg.SettlementRequestMessage;

public interface SettlementRequestProducer {

    void produce(SettlementRequestMessage settlementRequest);
}
