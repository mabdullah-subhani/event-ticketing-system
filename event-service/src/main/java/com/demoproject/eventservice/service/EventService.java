package com.demoproject.eventservice.service;

import com.demoproject.eventservice.dto.EventDTO;
import com.demoproject.eventservice.entity.Event;
import com.demoproject.eventservice.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    public Event createEvent(Event event) {
        event.setAvailableTickets(event.getTotalTickets());
        return eventRepository.save(event);
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id).orElse(null);
    }

    public List<Event> searchEventsByName(String name) {
        return eventRepository.findByNameContainingIgnoreCase(name);
    }

    public Event updateEvent(Long id, EventDTO dto) {
        Event existingEvent = eventRepository.findById(id).orElse(null);
        if (existingEvent == null) {
            return null;
        }

        if (dto.getName() != null) existingEvent.setName(dto.getName());
        if (dto.getLocation() != null) existingEvent.setLocation(dto.getLocation());
        if (dto.getDate() != null) existingEvent.setDate(dto.getDate());
        if (dto.getTotalTickets() != null) existingEvent.setTotalTickets(dto.getTotalTickets());
        if (dto.getAvailableTickets() != null) existingEvent.setAvailableTickets(dto.getAvailableTickets());

        return eventRepository.save(existingEvent);
    }

    public boolean deleteEvent(Long id) {
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean updateAvailableTickets(Long eventId, int bookedTickets) {
        Optional<Event> eventOpt = eventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            return false;  // Event not found
        }

        Event event = eventOpt.get();

        int updatedAvailableTickets = event.getAvailableTickets() - bookedTickets;

        if (updatedAvailableTickets < 0) {
            // Not enough tickets available
            return false;
        }

        event.setAvailableTickets(updatedAvailableTickets);
        eventRepository.save(event);
        return true;
    }

}