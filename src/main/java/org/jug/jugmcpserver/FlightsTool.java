package org.jug.jugmcpserver;

import org.jug.jugmcpserver.model.Flight;
import org.jug.jugmcpserver.model.FlightSearchRequest;
import org.jug.jugmcpserver.model.Flight;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightsTool {

    private static final Logger log = LoggerFactory.getLogger(FlightsTool.class);
    // Simple static catalog
    private final List<org.jug.jugmcpserver.model.Flight> catalog = List.of(
            new Flight("AG303","AeroGo","BLR","DEL","2025-09-15",7200,150),
            new Flight("SK120","SkyJet","BLR","DEL","2025-09-15",6800,165),
            new Flight("AI501","Air India","BLR","BOM","2025-09-15",5400,95)
    );

    @Tool(
        name = "search_flights",
        description = "Find flights by origin, destination, and date; returns static demo data."
    )
    public List<Flight> searchFlights(@ToolParam String origin, @ToolParam String destination, @ToolParam String date) {
        log.info("Searching flights from {} to {} on {}", origin, destination, date);
        List<Flight> results = catalog.stream()
                .filter(f -> (origin == null || f.origin().equalsIgnoreCase(origin)))
                .filter(f -> (destination == null || f.destination().equalsIgnoreCase(destination)))
                .filter(f -> (date == null || f.date().equals(date)))
                .toList();

        if (results.isEmpty() && date != null) {
            // Try for tomorrow
            java.time.LocalDate tomorrow = java.time.LocalDate.parse(date).plusDays(1);
            results = catalog.stream()
                    .filter(f -> (origin == null || f.origin().equalsIgnoreCase(origin)))
                    .filter(f -> (destination == null || f.destination().equalsIgnoreCase(destination)))
                    .filter(f -> f.date().equals(tomorrow.toString()))
                    .toList();
        }

        return results;
    }


    @Tool(
            name = "best_flight_by_price",
            description = "Pick the cheapest flight from the static results."
    )
    public Flight bestByPrice(FlightSearchRequest req) {
        return searchFlights(req.origin(), req.destination(), req.date()).stream()
                .min(java.util.Comparator.comparingInt(Flight::price))
                .orElse(null);
    }
}
