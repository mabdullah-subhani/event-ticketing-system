package com.demoproject.ticketservice.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EventDTO {

    private String name;
    private String location;
    private LocalDate date;
    private Integer totalTickets;
    private Integer availableTickets;

}
