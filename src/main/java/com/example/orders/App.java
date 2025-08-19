package com.example.orders;

import com.example.orders.events.Event;
import com.example.orders.ingestion.EventReader;
import com.example.orders.observer.AlertObserver;
import com.example.orders.observer.LoggerObserver;
import com.example.orders.processing.EventProcessor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class App {

    public static void main(String[] args) {
        Path eventsPath = null;

        if (args.length > 0) {
            eventsPath = Path.of(args[0]);
        } else {
            // Load default sample file from resources
            try (InputStream in = App.class.getResourceAsStream("/sample-data/events.ndjson")) {
                if (in == null) {
                    System.err.println("Sample events file not found on classpath: /sample-data/events.ndjson");
                    System.exit(1);
                }
                // copy to a temp file so our reader can stream it easily
                eventsPath = Files.createTempFile("events", ".ndjson");
                Files.copy(in, eventsPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.err.println("Failed to load sample events: " + e.getMessage());
                System.exit(1);
            }
        }

        EventProcessor processor = new EventProcessor();
        processor.registerObserver(new LoggerObserver());
        processor.registerObserver(new AlertObserver());

        EventReader reader = new EventReader(eventsPath);
        for (Event e : reader) {
            processor.process(e);
        }

        System.out.println("\n=== Final Orders ===");
        processor.getAllOrders().forEach(System.out::println);
    }
}
