package com.demoproject.eventservice.controller;


import com.demoproject.eventservice.dto.EventDTO;
import com.demoproject.eventservice.entity.Event;
import com.demoproject.eventservice.service.EventService;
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
@RequestMapping("/events")
public class EventController {

    @Autowired
    private EventService eventService;

    @Operation(summary = "Create a new event")
    @ApiResponse(responseCode = "200", description = "Event created successfully")
    @PostMapping
    @PreAuthorize("hasRole('EVENT_CREATOR')")

    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        Event created = eventService.createEvent(event);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "Get all events")
    @ApiResponse(responseCode = "200", description = "List of all events")
    @GetMapping
    @PreAuthorize("hasAnyRole('EVENT_CREATOR','TICKET_CONSUMER')")
    public ResponseEntity<List<Event>> getAllEvents() {
        List<Event> events = eventService.getAllEvents();
        return ResponseEntity.ok(events);
    }

    @Operation(summary = "Get event by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the event"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EVENT_CREATOR','TICKET_CONSUMER')")
    public ResponseEntity<?> getEventById(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        if (event != null) {
            return ResponseEntity.ok(event);
        }
        return ResponseEntity.status(404).body("Event not found with ID: " + id);
    }

    @GetMapping("internal/{id}")
    public ResponseEntity<?> getEventForTicket(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        if (event != null) {
            return ResponseEntity.ok(event);
        }
        return ResponseEntity.status(404).body("Event not found with ID: " + id);
    }

    @Operation(summary = "Search events by name")
    @ApiResponse(responseCode = "200", description = "List of events matching the name")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('EVENT_CREATOR','TICKET_CONSUMER')")
    public ResponseEntity<List<Event>> searchEvents(@RequestParam String name) {
        List<Event> events = eventService.searchEventsByName(name);
        return ResponseEntity.ok(events);
    }

    @Operation(summary = "Update event partially using DTO")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Event updated successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @PutMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('EVENT_CREATOR')")
    public ResponseEntity<?> updateEvent(@PathVariable Long id, @RequestBody EventDTO dto) {
        Event updated = eventService.updateEvent(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.status(404).body("Event not found with ID: " + id);
    }

    @Operation(summary = "Delete event by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Event deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('EVENT_CREATOR')")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id) {
        boolean deleted = eventService.deleteEvent(id);
        if (deleted) {
            return ResponseEntity.ok("Event with ID " + id + " deleted successfully.");
        } else {
            return ResponseEntity.status(404).body("Event not found with ID: " + id);
        }
    }

    @Operation(summary = "Update available tickets after booking")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Availability updated successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found or insufficient tickets")
    })
    @PutMapping("/update-availability/{id}")
    public ResponseEntity<String> updateAvailableTickets(
            @PathVariable Long id,
            @RequestParam int bookedTickets) {

        boolean updated = eventService.updateAvailableTickets(id, bookedTickets);
        if (updated) {
            return ResponseEntity.ok("Availability updated successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Event not found or insufficient tickets");
    }
}

