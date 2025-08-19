package com.example.orders.ingestion;

import com.example.orders.events.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

public class EventReader implements Iterable<Event> {

    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public EventReader(Path file) {
        this.file = file;
    }
    
    // hatchling
    @Override
    public Iterator<Event> iterator() {
        try {
            BufferedReader br = Files.newBufferedReader(file);
            return br.lines().<Event>map(line -> {
                try {
                    JsonNode node = mapper.readTree(line);
                    String type = node.hasNonNull("eventType") ? node.get("eventType").asText() : "Unknown";
                    EventType et = parseType(type);

                    Event e;
                    switch (et) {
                        case OrderCreated -> e = mapper.treeToValue(node, OrderCreatedEvent.class);
                        case PaymentReceived -> e = mapper.treeToValue(node, PaymentReceivedEvent.class);
                        case ShippingScheduled -> e = mapper.treeToValue(node, ShippingScheduledEvent.class);
                        case OrderCancelled -> e = mapper.treeToValue(node, OrderCancelledEvent.class);
                        default -> {
                            System.out.println("[WARN] Unknown eventType in JSON: " + type);
                            e = null;
                        }
                    }
                    if (e != null) e.setEventType(et);
                    return e;
                } catch (Exception ex) {
                    System.out.println("[WARN] Failed to parse line: " + ex.getMessage());
                    return null;
                }
            }).iterator();
        } catch (IOException io) {
            throw new RuntimeException("Unable to open events file: " + file, io);
        }
    }

    private EventType parseType(String t) {
        for (EventType et : EventType.values()) {
            if (et.name().equalsIgnoreCase(t)) return et;
        }
        return EventType.Unknown;
    }
}
