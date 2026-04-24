package sporty.ha.event_outcome_processor.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sporty.ha.event_outcome_processor.messaging.msg.SettlementRequestMessage;
import sporty.ha.event_outcome_processor.persistence.BetRepository;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final BetRepository betRepository;

    @Transactional
    public void settle(SettlementRequestMessage settlementRequestMessage) {
        var bet = betRepository.findById(settlementRequestMessage.betId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bet not found: id=" + settlementRequestMessage.betId()
                ));

        bet.settle(settlementRequestMessage.betResultStatus());
        betRepository.save(bet);
    }
}
