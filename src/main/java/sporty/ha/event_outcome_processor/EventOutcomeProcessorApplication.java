package sporty.ha.event_outcome_processor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableKafka
public class EventOutcomeProcessorApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventOutcomeProcessorApplication.class, args);
	}

}
