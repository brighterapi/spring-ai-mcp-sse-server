package org.jug.jugmcpserver.model;

public record Flight(
        String flight, String airline, String origin, String destination,
        String date, int price, int durationMin) {}