package sporty.ha.event_outcome_processor.messaging.msg;

import sporty.ha.event_outcome_processor.persistence.BetResultStatus;

import java.math.BigDecimal;

public record SettlementRequestMessage(
        Long betId,
        Long eventId,
        BigDecimal amount,
        BetResultStatus betResultStatus
) {
}
