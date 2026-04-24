package sporty.ha.event_outcome_processor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import sporty.ha.event_outcome_processor.messaging.EventOutcomeProducer;
import sporty.ha.event_outcome_processor.messaging.SettlementRequestProducer;
import sporty.ha.event_outcome_processor.messaging.msg.EventOutcomeMessage;
import sporty.ha.event_outcome_processor.service.BetSettlementService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.kafka.listener.auto-startup=false"
)
class EventOutcomeProcessorApplicationTests {

	@MockitoBean
	private EventOutcomeProducer eventOutcomeProducer;

    @MockitoBean
    private SettlementRequestProducer settlementRequestProducer;

    @Autowired
    private BetSettlementService betSettlementService;

    @Value("${local.server.port}")
    private int port;

    @BeforeEach
    void setUp() {
        reset(eventOutcomeProducer, settlementRequestProducer);
    }

	@Test
	void contextLoads() {
	}

	@Test
    void settleBetsShouldSendSettlementRequestForEachPendingBetOfEvent() {
        int processedCount = betSettlementService.settleBets(
                new EventOutcomeMessage(1001L, "Real Madrid vs Barcelona", 501L)
        );

        assertThat(processedCount).isEqualTo(2);
        verify(settlementRequestProducer, times(2)).produce(any());
    }

	@Test
    void publishShouldReturnAcceptedAndForwardEventOutcomeToProducer() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/event-outcomes"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("""
                        {
                          "eventId": 1001,
                          "eventName": "Real Madrid vs Barcelona",
                          "winnerId": 501
                        }
                        """))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        assertThat(response.statusCode()).isEqualTo(202);
        assertThat(response.body()).contains("\"eventId\":1001");
        verify(eventOutcomeProducer, times(1)).produce(
                new EventOutcomeMessage(1001L, "Real Madrid vs Barcelona", 501L)
        );
    }

    @Test
    void settleBetsShouldNotSendSettlementRequestsWhenEventHasNoPendingBets() {
        int processedCount = betSettlementService.settleBets(
                new EventOutcomeMessage(9999L, "No Bets Event", 1L)
        );

        assertThat(processedCount).isEqualTo(0);
        verifyNoInteractions(settlementRequestProducer);
    }

}
