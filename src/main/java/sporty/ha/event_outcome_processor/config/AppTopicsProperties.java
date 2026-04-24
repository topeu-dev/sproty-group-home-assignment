package sporty.ha.event_outcome_processor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "app.kafka.topics")
@Getter
@Setter
public class AppTopicsProperties {
    private String eventOutcomes;
}
