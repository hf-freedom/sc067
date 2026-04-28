package com.enterprise.event.controller;

import com.enterprise.event.entity.Participant;
import com.enterprise.event.service.ParticipantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/participants")
@CrossOrigin(origins = "http://localhost:3004")
public class ParticipantController {

    @Autowired
    private ParticipantService participantService;

    @GetMapping
    public List<Participant> getAllParticipants() {
        return participantService.getAllParticipants();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Participant> getParticipantById(@PathVariable Long id) {
        Participant participant = participantService.getParticipantById(id);
        if (participant == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(participant);
    }

    @GetMapping("/event/{eventId}")
    public List<Participant> getParticipantsByEventId(@PathVariable Long eventId) {
        return participantService.getParticipantsByEventId(eventId);
    }

    @GetMapping("/event/{eventId}/checked-in")
    public List<Participant> getCheckedInParticipants(@PathVariable Long eventId) {
        return participantService.getCheckedInParticipants(eventId);
    }

    @GetMapping("/event/{eventId}/registered")
    public List<Participant> getRegisteredParticipants(@PathVariable Long eventId) {
        return participantService.getRegisteredParticipants(eventId);
    }

    @GetMapping("/event/{eventId}/stats")
    public ResponseEntity<Map<String, Object>> getParticipantStats(@PathVariable Long eventId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("checkInCount", participantService.getCheckInCount(eventId));
        stats.put("registeredCount", participantService.getRegisteredCount(eventId));
        stats.put("isEventFull", participantService.isEventFull(eventId));
        stats.put("availableSlots", participantService.getAvailableSlots(eventId));
        return ResponseEntity.ok(stats);
    }

    @PostMapping
    public ResponseEntity<Participant> registerParticipant(@RequestBody Participant participant) {
        try {
            Participant registered = participantService.registerParticipant(participant);
            return ResponseEntity.ok(registered);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/check-in")
    public ResponseEntity<Participant> checkIn(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        try {
            String checkInMethod = body != null ? body.getOrDefault("checkInMethod", "manual") : "manual";
            Participant checkedIn = participantService.checkIn(id, checkInMethod);
            if (checkedIn == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(checkedIn);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Participant> cancelRegistration(@PathVariable Long id) {
        try {
            Participant cancelled = participantService.cancelRegistration(id);
            if (cancelled == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(cancelled);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Participant> updateParticipant(@PathVariable Long id, @RequestBody Participant participant) {
        Participant updated = participantService.updateParticipant(id, participant);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteParticipant(@PathVariable Long id) {
        boolean deleted = participantService.deleteParticipant(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", deleted);
        return ResponseEntity.ok(result);
    }
}
