# Event Outcome Processor

Spring Boot `4.0.6` / Java `21` backend that accepts event outcomes, publishes them to `Kafka`, finds matching pending bets in `H2`, and settles them inside the same application.

## Stack

- Spring Boot 4.0.6
- Java 21
- Gradle
- Kafka via Docker Compose
- H2 in-memory database
- Liquibase YAML changelogs

## Structure

The code is split by responsibility:

- `api` - HTTP controllers and request/response DTOs
- `messaging` - Kafka producer and consumer, producer interfaces, and internal message contracts
- `service` - settlement orchestration and mocked settlement execution
- `persistence` - JPA entities, enums, and Spring Data repositories
- `config` - Kafka and application properties configuration

## Flow

1. `POST /api/event-outcomes` publishes an event outcome to Kafka topic `event-outcomes`.
2. Kafka consumer receives the event outcome.
3. Pending bets for the same `eventId` are fetched from H2 in batches.
4. For each matching bet, the service creates a settlement request and sends it through `SettlementRequestProducer`.
5. RocketMQ is not used in this assignment. `SettlementRequestProducer` is mocked and immediately settles the bet inside the same application.
6. The bet is persisted as `WON` or `LOST`, and the consumer logs how many bets were processed.

## Run

Start Kafka:

```bash
docker compose up -d
```

Run the app:

```bash
./gradlew bootRun
```

The app uses `localhost:9092` by default.

## Example Request

```bash
curl -X POST http://localhost:8080/api/event-outcomes \
  -H 'Content-Type: application/json' \
  -d '{
    "eventId": 1001,
    "eventName": "Real Madrid vs Barcelona",
    "winnerId": 501
  }'
```

Expected response:

```json
{
  "eventId": 1001
}
```

## Seed Data

The application starts with three in-memory bets:

- Bet `1` and bet `2` belong to event `1001`.
- Bet `3` belongs to event `1002`.

Posting an outcome for event `1001` marks the first two bets as `WON` and `LOST` while leaving the third one pending.

Database schema and seed data are managed by Liquibase YAML changelogs under `src/main/resources/db/changelog`.
The seed data changeset uses the `dev` context.

## Testing

Run the test suite:

```bash
./gradlew test
```

The integration test verifies that consuming an outcome for event `1001` settles the first two bets and leaves the third bet unchanged.
The test suite also verifies the HTTP endpoint response and the scenario where an event has no matching bets.
The tests are component-oriented and do not require Kafka to be running.

## Useful Endpoints

- API: `POST /api/event-outcomes`
- H2 Console: `http://localhost:8080/h2-console`

H2 connection details:

- JDBC URL: `jdbc:h2:mem:eventdb`
- User: `sa`
- Password: empty
