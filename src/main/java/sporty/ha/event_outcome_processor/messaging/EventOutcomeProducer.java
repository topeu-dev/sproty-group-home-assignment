package sporty.ha.event_outcome_processor.messaging;

import sporty.ha.event_outcome_processor.messaging.msg.EventOutcomeMessage;

public interface EventOutcomeProducer {
    void produce(EventOutcomeMessage message);
}
