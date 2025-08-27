package com.demoproject.ticketservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
@Table(name = "ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long eventId;
    private String userName;
    private String ticketType;
    private int numberOfTickets;
    private Integer paymentAmount;
    private LocalDate bookingDate;

}
