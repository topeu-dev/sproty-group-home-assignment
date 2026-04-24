package sporty.ha.event_outcome_processor.messaging.msg;

public record EventOutcomeMessage(
        Long eventId,
        String eventName,
        Long winnerId
) {
}
