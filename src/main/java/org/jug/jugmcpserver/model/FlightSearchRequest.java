package org.jug.jugmcpserver.model;

public record FlightSearchRequest(String origin, String destination, String date) {}