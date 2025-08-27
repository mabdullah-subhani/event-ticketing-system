package com.demoproject.ticketservice.controller;

import com.demoproject.ticketservice.dto.TicketDTO;
import com.demoproject.ticketservice.entity.Ticket;
import com.demoproject.ticketservice.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Operation(summary = "Book a new ticket")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket booked successfully"),
            @ApiResponse(responseCode = "400", description = "Ticket booking failed")
    })
    @PostMapping("/book")
    @PreAuthorize("hasRole('TICKET_CONSUMER')")
    public ResponseEntity<?> bookTicket(@RequestBody TicketDTO dto) {
        Ticket ticket = ticketService.bookTicket(dto);
        if (ticket != null) {
            return ResponseEntity.ok(ticket);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ticket booking failed");
    }

    @Operation(summary = "Cancel a ticket by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    @DeleteMapping("/cancel/{id}")
    @PreAuthorize("hasRole('TICKET_CONSUMER')")
    public ResponseEntity<String> cancelTicket(@PathVariable Long id) {
        String message = ticketService.cancelTicket(id);
        if (message.equals("Ticket cancelled successfully")) {
            return ResponseEntity.ok(message);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
    }

    @Operation(summary = "Get all booked tickets")
    @ApiResponse(responseCode = "200", description = "List of all booked tickets")
    @GetMapping
    @PreAuthorize("hasRole('EVENT_CREATOR')")
    public List<Ticket> getAllTickets() {
        return ticketService.getAllTickets();
    }

    @Operation(summary = "Get ticket by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the ticket"),
            @ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EVENT_CREATOR','TICKET_CONSUMER')")
    public ResponseEntity<?> getTicketById(@PathVariable Long id) {
        Ticket ticket = ticketService.getTicketById(id);
        if (ticket != null) {
            return ResponseEntity.ok(ticket);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ticket not found");
    }

    @Operation(summary = "Get tickets by user name")
    @ApiResponse(responseCode = "200", description = "List of tickets for the specified user")
    @GetMapping("/user")
    @PreAuthorize("hasAnyRole('EVENT_CREATOR')")
    public List<Ticket> getTicketsByUser(@RequestParam String userName) {
        return ticketService.getTicketsByUser(userName);
    }

}