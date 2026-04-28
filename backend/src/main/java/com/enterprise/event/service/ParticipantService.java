package com.enterprise.event.service;

import com.enterprise.event.entity.Event;
import com.enterprise.event.entity.Participant;
import com.enterprise.event.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParticipantService {

    @Autowired
    private InMemoryStore inMemoryStore;

    @Autowired
    private EventService eventService;

    public List<Participant> getAllParticipants() {
        return new ArrayList<>(inMemoryStore.getParticipants().values());
    }

    public Participant getParticipantById(Long id) {
        return inMemoryStore.getParticipants().get(id);
    }

    public List<Participant> getParticipantsByEventId(Long eventId) {
        return inMemoryStore.getParticipants().values().stream()
                .filter(p -> eventId.equals(p.getEventId()))
                .collect(Collectors.toList());
    }

    public List<Participant> getCheckedInParticipants(Long eventId) {
        return inMemoryStore.getParticipants().values().stream()
                .filter(p -> eventId.equals(p.getEventId()) && p.isCheckedIn())
                .collect(Collectors.toList());
    }

    public List<Participant> getRegisteredParticipants(Long eventId) {
        return inMemoryStore.getParticipants().values().stream()
                .filter(p -> eventId.equals(p.getEventId()) && 
                        p.getStatus() == Participant.ParticipantStatus.REGISTERED)
                .collect(Collectors.toList());
    }

    public int getCheckInCount(Long eventId) {
        return (int) inMemoryStore.getParticipants().values().stream()
                .filter(p -> eventId.equals(p.getEventId()) && p.isCheckedIn())
                .count();
    }

    public int getRegisteredCount(Long eventId) {
        return (int) inMemoryStore.getParticipants().values().stream()
                .filter(p -> eventId.equals(p.getEventId()) && 
                        p.getStatus() == Participant.ParticipantStatus.REGISTERED)
                .count();
    }

    public Participant registerParticipant(Participant participant) {
        Event event = eventService.getEventById(participant.getEventId());
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        if (event.getStatus() != Event.EventStatus.APPROVED && 
            event.getStatus() != Event.EventStatus.ONGOING) {
            throw new RuntimeException("活动未开放报名");
        }
        
        int currentRegistered = getRegisteredCount(participant.getEventId());
        if (currentRegistered >= event.getExpectedParticipants()) {
            throw new RuntimeException("活动名额已满");
        }
        
        participant.setId(inMemoryStore.generateParticipantId());
        participant.setStatus(Participant.ParticipantStatus.REGISTERED);
        participant.setRegistrationTime(LocalDateTime.now());
        participant.setCheckedIn(false);
        participant.setCreatedAt(LocalDateTime.now());
        participant.setUpdatedAt(LocalDateTime.now());
        
        inMemoryStore.getParticipants().put(participant.getId(), participant);
        
        event.setRegisteredParticipants(getRegisteredCount(participant.getEventId()));
        
        return participant;
    }

    public Participant checkIn(Long participantId, String checkInMethod) {
        Participant participant = inMemoryStore.getParticipants().get(participantId);
        if (participant == null) {
            return null;
        }
        
        if (participant.isCheckedIn()) {
            throw new RuntimeException("参会人员已签到");
        }
        
        Event event = eventService.getEventById(participant.getEventId());
        if (event == null || (event.getStatus() != Event.EventStatus.APPROVED && event.getStatus() != Event.EventStatus.ONGOING)) {
            throw new RuntimeException("活动未开放签到");
        }
        
        participant.setCheckedIn(true);
        participant.setCheckInTime(LocalDateTime.now());
        participant.setCheckInMethod(checkInMethod);
        participant.setStatus(Participant.ParticipantStatus.CHECKED_IN);
        participant.setUpdatedAt(LocalDateTime.now());
        
        inMemoryStore.getParticipants().put(participant.getId(), participant);
        
        return participant;
    }

    public Participant cancelRegistration(Long participantId) {
        Participant participant = inMemoryStore.getParticipants().get(participantId);
        if (participant == null) {
            return null;
        }
        
        if (participant.isCheckedIn()) {
            throw new RuntimeException("已签到人员无法取消报名");
        }
        
        participant.setStatus(Participant.ParticipantStatus.CANCELLED);
        participant.setUpdatedAt(LocalDateTime.now());
        
        Event event = eventService.getEventById(participant.getEventId());
        if (event != null) {
            event.setRegisteredParticipants(getRegisteredCount(participant.getEventId()));
        }
        
        return participant;
    }

    public Participant updateParticipant(Long id, Participant updatedParticipant) {
        Participant existing = inMemoryStore.getParticipants().get(id);
        if (existing == null) {
            return null;
        }
        
        existing.setName(updatedParticipant.getName());
        existing.setPhone(updatedParticipant.getPhone());
        existing.setEmail(updatedParticipant.getEmail());
        existing.setCompany(updatedParticipant.getCompany());
        existing.setPosition(updatedParticipant.getPosition());
        existing.setUpdatedAt(LocalDateTime.now());
        
        return existing;
    }

    public boolean deleteParticipant(Long id) {
        Participant participant = inMemoryStore.getParticipants().get(id);
        if (participant == null) {
            return false;
        }
        
        if (participant.isCheckedIn()) {
            return false;
        }
        
        inMemoryStore.getParticipants().remove(id);
        
        Event event = eventService.getEventById(participant.getEventId());
        if (event != null) {
            event.setRegisteredParticipants(getRegisteredCount(participant.getEventId()));
        }
        
        return true;
    }

    public boolean isEventFull(Long eventId) {
        Event event = eventService.getEventById(eventId);
        if (event == null) {
            return false;
        }
        
        int currentRegistered = getRegisteredCount(eventId);
        return currentRegistered >= event.getExpectedParticipants();
    }

    public int getAvailableSlots(Long eventId) {
        Event event = eventService.getEventById(eventId);
        if (event == null) {
            return 0;
        }
        
        int currentRegistered = getRegisteredCount(eventId);
        return Math.max(0, event.getExpectedParticipants() - currentRegistered);
    }
}
