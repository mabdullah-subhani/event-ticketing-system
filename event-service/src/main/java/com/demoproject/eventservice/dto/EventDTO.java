package com.demoproject.eventservice.dto;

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
