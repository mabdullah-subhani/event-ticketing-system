package com.demoproject.ticketservice.service;

import com.demoproject.ticketservice.client.EventClient;
import com.demoproject.ticketservice.dto.EventDTO;
import com.demoproject.ticketservice.dto.TicketDTO;
import com.demoproject.ticketservice.entity.Ticket;
import com.demoproject.ticketservice.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private EventClient eventClient;

    public Ticket bookTicket(TicketDTO dto) {
        // 1. Get event details via Feign client
        ResponseEntity<EventDTO> eventResponse = eventClient.getEventForTicket(dto.getEventId());

        if (!eventResponse.getStatusCode().is2xxSuccessful() || eventResponse.getBody() == null) {
            return null; // Event not found or error occurred
        }

        EventDTO event = eventResponse.getBody();

        // 2. Check ticket availability
        if (event.getAvailableTickets() < dto.getNumberOfTickets()) {
            return null; // Not enough tickets available
        }

        // 3. Update available tickets
        ResponseEntity<String> updateResponse = eventClient.updateAvailableTickets(
                dto.getEventId(),
                dto.getNumberOfTickets()
        );

        if (!updateResponse.getStatusCode().is2xxSuccessful()) {
            return null; // Failed to update tickets
        }

        // 4. Save ticket locally
        Ticket ticket = new Ticket();
        ticket.setUserName(dto.getUserName());
        ticket.setTicketType(dto.getTicketType());
        ticket.setNumberOfTickets(dto.getNumberOfTickets());
        ticket.setPaymentAmount(dto.getPaymentAmount());
        ticket.setBookingDate(LocalDate.now());
        ticket.setEventId(dto.getEventId());

        return ticketRepository.save(ticket);
    }


    public String cancelTicket(Long ticketId) {
        // Step 1: Find ticket
        Ticket ticket = ticketRepository.findById(ticketId).orElse(null);
        if (ticket == null) {
            return "Ticket not found";
        }

        // Step 2: Restore available tickets using Feign client
        // We pass negative number of tickets to restore availability
        ResponseEntity<String> updateResponse = eventClient.updateAvailableTickets(
                ticket.getEventId(),
                -ticket.getNumberOfTickets()
        );

        if (!updateResponse.getStatusCode().is2xxSuccessful()) {
            return "Failed to update available tickets";
        }

        // Step 3: Delete ticket locally
        ticketRepository.deleteById(ticketId);
        return "Ticket cancelled successfully";
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id).orElse(null);
    }

    public List<Ticket> getTicketsByUser(String userName) {
        return ticketRepository.findByUserName(userName);
    }

}
