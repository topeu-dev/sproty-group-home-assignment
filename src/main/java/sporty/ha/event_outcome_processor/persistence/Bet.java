package sporty.ha.event_outcome_processor.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "bets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private Long eventMarketId;

    @Column(nullable = false)
    private Long eventWinnerId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal betAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SettlementStatus settlementStatus = SettlementStatus.PENDING;

    public void markSettlementInProgress() {
        if (settlementStatus == SettlementStatus.PENDING) {
            this.settlementStatus = SettlementStatus.SETTLEMENT_IN_PROGRESS;
        }
    }

    public void settle(BetResultStatus betResultStatus) {
        if (settlementStatus == SettlementStatus.PENDING || settlementStatus == SettlementStatus.SETTLEMENT_IN_PROGRESS) {
            this.settlementStatus = betResultStatus == BetResultStatus.WON
                    ? SettlementStatus.WON
                    : SettlementStatus.LOST;
        }
    }
}
