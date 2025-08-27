package com.demoproject.ticketservice.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TicketDTO {

    private Long id;
    private Long eventId;
    private String userName;
    private String ticketType;
    private int numberOfTickets;
    private Integer paymentAmount;
    private LocalDate bookingDate;
}
