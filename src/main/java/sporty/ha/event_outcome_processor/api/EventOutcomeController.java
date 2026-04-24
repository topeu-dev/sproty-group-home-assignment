package sporty.ha.event_outcome_processor.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sporty.ha.event_outcome_processor.api.dto.EventOutcomeRequest;
import sporty.ha.event_outcome_processor.api.dto.EventOutcomeResponse;
import sporty.ha.event_outcome_processor.messaging.msg.EventOutcomeMessage;
import sporty.ha.event_outcome_processor.messaging.EventOutcomeProducer;

@RestController
@RequestMapping("/api/event-outcomes")
@RequiredArgsConstructor
public class EventOutcomeController {

    private final EventOutcomeProducer eventOutcomeProducer;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public EventOutcomeResponse publish(@Valid @RequestBody EventOutcomeRequest request) {
        EventOutcomeMessage message = new EventOutcomeMessage(
                request.eventId(),
                request.eventName(),
                request.winnerId()
        );

        eventOutcomeProducer.produce(message);
        return new EventOutcomeResponse(request.eventId());
    }
}
