package com.demoproject.ticketservice.client;

import com.demoproject.ticketservice.dto.EventDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "event-service")
public interface EventClient {

    @GetMapping("events/internal/{id}")
    ResponseEntity<EventDTO> getEventForTicket(@PathVariable("id") Long id);

    @PutMapping("/events/update-availability/{id}")
    ResponseEntity<String> updateAvailableTickets(@PathVariable("id") Long id,
                                                  @RequestParam int bookedTickets);
}
