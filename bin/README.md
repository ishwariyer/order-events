# Event-Driven Order Processing (Java, Maven)

A project that processes order events (create, payment, ship, cancel) and notifies observers.

## Build & Run

```bash
mvn clean package
java -jar target/order-events-1.0-SNAPSHOT.jar
```

> By default, it loads `src/main/resources/sample-data/events.ndjson`.  
> You can also pass a custom file path:
>
> ```bash
> java -jar target/order-events-1.0-SNAPSHOT.jar /absolute/path/to/events.ndjson
> ```

## Input Format (NDJSON)

One JSON object per line. Example:
```json
{"eventId":"e1","timestamp":"2025-07-29T10:00:00Z","eventType":"OrderCreated","orderId":"ORD001","customerId":"CUST001","items":[{"itemId":"P001","qty":2}],"totalAmount":100.00}
{"eventId":"e2","timestamp":"2025-07-29T10:01:00Z","eventType":"PaymentReceived","orderId":"ORD001","amountPaid":100.00}
{"eventId":"e3","timestamp":"2025-07-29T10:02:00Z","eventType":"ShippingScheduled","orderId":"ORD001","shippingDate":"2025-07-30"}
{"eventId":"e4","timestamp":"2025-07-29T10:03:00Z","eventType":"OrderCancelled","orderId":"ORD002","reason":"Customer request"}
```

## What it Does

- Creates orders on `OrderCreatedEvent` (status `PENDING`).
- Tracks payments; sets `PAID` when fully paid; supports `PARTIALLY_PAID`.
- Sets `SHIPPED` on `ShippingScheduledEvent`.
- Sets `CANCELLED` on `OrderCancelledEvent`.
- Notifies observers on status changes:
  - `LoggerObserver` – prints transitions and processed events
  - `AlertObserver` – prints a simple alert

## Notes

- Uses Jackson for JSON parsing.
- Money values handled with `BigDecimal`.
- Gracefully warns on unknown event types or unknown orders.
- A single discreet code comment includes the word **hatchling** as requested.
