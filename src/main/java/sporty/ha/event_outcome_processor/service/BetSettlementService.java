package sporty.ha.event_outcome_processor.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sporty.ha.event_outcome_processor.config.BetSettlementProperties;
import sporty.ha.event_outcome_processor.messaging.msg.EventOutcomeMessage;
import sporty.ha.event_outcome_processor.messaging.msg.SettlementRequestMessage;
import sporty.ha.event_outcome_processor.messaging.SettlementRequestProducer;
import sporty.ha.event_outcome_processor.persistence.Bet;
import sporty.ha.event_outcome_processor.persistence.BetRepository;
import sporty.ha.event_outcome_processor.persistence.BetResultStatus;
import sporty.ha.event_outcome_processor.persistence.SettlementStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BetSettlementService {

    private final BetRepository betRepository;
    private final BetSettlementProperties betSettlementProperties;
    private final SettlementRequestProducer settlementRequestProducer;

    @Transactional
    public int settleBets(EventOutcomeMessage eventOutcomeMessage) {
        int processedCount = 0;
        int batchSize = betSettlementProperties.getBatchSize();

        List<Bet> pendingBets;

        do {
            pendingBets = betRepository.findByEventIdAndSettlementStatusOrderById(
                    eventOutcomeMessage.eventId(),
                    SettlementStatus.PENDING,
                    PageRequest.of(0, batchSize)
            );

            for (Bet bet : pendingBets) {
                bet.markSettlementInProgress();
                settlementRequestProducer.produce(new SettlementRequestMessage(
                        bet.getId(),
                        bet.getEventId(),
                        bet.getBetAmount(),
                        bet.getEventWinnerId().equals(eventOutcomeMessage.winnerId())
                                ? BetResultStatus.WON
                                : BetResultStatus.LOST
                ));
            }

            betRepository.saveAll(pendingBets);

            processedCount += pendingBets.size();
        }
        while (pendingBets.size() == batchSize);

        return processedCount;
    }
}
