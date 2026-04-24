package sporty.ha.event_outcome_processor.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import sporty.ha.event_outcome_processor.config.AppTopicsProperties;
import sporty.ha.event_outcome_processor.messaging.msg.EventOutcomeMessage;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventOutcomeKafkaProducer implements EventOutcomeProducer {

    private final KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;
    private final AppTopicsProperties topicsProperties;

    @Override
    public void produce(EventOutcomeMessage message) {
        String topic = topicsProperties.getEventOutcomes();
        kafkaTemplate.send(topic, String.valueOf(message.eventId()), message);
        log.info("Published event outcome to Kafka topic={} eventId={}", topic, message.eventId());
    }
}
