package com.enterprise.event.controller;

import com.enterprise.event.entity.Event;
import com.enterprise.event.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "http://localhost:3004")
public class EventController {

    @Autowired
    private EventService eventService;

    @GetMapping
    public List<Event> getAllEvents() {
        return eventService.getAllEvents();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(event);
    }

    @PostMapping
    public Event createEvent(@RequestBody Event event) {
        return eventService.createEvent(event);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(@PathVariable Long id, @RequestBody Event event) {
        Event updated = eventService.updateEvent(id, event);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteEvent(@PathVariable Long id) {
        boolean deleted = eventService.deleteEvent(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", deleted);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<Event> submitForApproval(@PathVariable Long id) {
        try {
            Event event = eventService.submitForApproval(id);
            if (event == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(event);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Event> approveEvent(@PathVariable Long id) {
        Event event = eventService.approveEvent(id);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(event);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Event> rejectEvent(@PathVariable Long id) {
        Event event = eventService.rejectEvent(id);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(event);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Event> cancelEvent(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        BigDecimal breachFee = BigDecimal.ZERO;
        if (body != null && body.containsKey("breachFee")) {
            try {
                breachFee = new BigDecimal(body.get("breachFee"));
            } catch (NumberFormatException ignored) {
            }
        }
        Event event = eventService.cancelEvent(id, breachFee);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(event);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Event> startEvent(@PathVariable Long id) {
        Event event = eventService.startEvent(id);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(event);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Event> completeEvent(@PathVariable Long id) {
        Event event = eventService.completeEvent(id);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(event);
    }

    @GetMapping("/status/{status}")
    public List<Event> getEventsByStatus(@PathVariable Event.EventStatus status) {
        return eventService.getEventsByStatus(status);
    }

    @GetMapping("/{id}/estimated-cost")
    public ResponseEntity<Map<String, BigDecimal>> getEstimatedCost(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        BigDecimal estimatedCost = eventService.calculateTotalEstimatedCost(id);
        Map<String, BigDecimal> result = new HashMap<>();
        result.put("estimatedCost", estimatedCost);
        result.put("totalBudget", event.getTotalBudget());
        result.put("occupiedBudget", event.getOccupiedBudget());
        return ResponseEntity.ok(result);
    }
}
