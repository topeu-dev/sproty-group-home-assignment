package sporty.ha.event_outcome_processor.config;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.bet-settlement")
@Getter
@Setter
@Validated
public class BetSettlementProperties {

    @Positive
    private int batchSize;
}
