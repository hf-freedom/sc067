package com.enterprise.event.service;

import com.enterprise.event.entity.*;
import com.enterprise.event.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EventService {

    @Autowired
    private InMemoryStore inMemoryStore;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private ServiceOrderService serviceOrderService;

    public List<Event> getAllEvents() {
        return new ArrayList<>(inMemoryStore.getEvents().values());
    }

    public Event getEventById(Long id) {
        return inMemoryStore.getEvents().get(id);
    }

    public Event createEvent(Event event) {
        event.setId(inMemoryStore.generateEventId());
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());
        event.setStatus(Event.EventStatus.DRAFT);
        event.setOccupiedBudget(BigDecimal.ZERO);
        event.setRegisteredParticipants(0);
        
        inMemoryStore.getEvents().put(event.getId(), event);
        return event;
    }

    public Event updateEvent(Long id, Event updatedEvent) {
        Event existing = inMemoryStore.getEvents().get(id);
        if (existing == null) {
            return null;
        }
        
        existing.setTheme(updatedEvent.getTheme());
        existing.setTotalBudget(updatedEvent.getTotalBudget());
        existing.setExpectedParticipants(updatedEvent.getExpectedParticipants());
        existing.setStartTime(updatedEvent.getStartTime());
        existing.setEndTime(updatedEvent.getEndTime());
        existing.setUpdatedAt(LocalDateTime.now());
        
        return existing;
    }

    public Event submitForApproval(Long eventId) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null || event.getStatus() != Event.EventStatus.DRAFT) {
            return null;
        }
        
        calculateAndOccupyBudget(eventId);
        
        event.setStatus(Event.EventStatus.PENDING_APPROVAL);
        event.setUpdatedAt(LocalDateTime.now());
        
        return event;
    }

    public Event approveEvent(Long eventId) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null || event.getStatus() != Event.EventStatus.PENDING_APPROVAL) {
            return null;
        }
        
        event.setStatus(Event.EventStatus.APPROVED);
        event.setUpdatedAt(LocalDateTime.now());
        
        generateSupplierServiceOrders(eventId);
        
        List<Supplier> suppliers = supplierService.getSuppliersByEventId(eventId);
        for (Supplier supplier : suppliers) {
            if (supplier.getStatus() == Supplier.SupplierStatus.PENDING) {
                supplier.setStatus(Supplier.SupplierStatus.APPROVED);
                supplier.setUpdatedAt(LocalDateTime.now());
            }
        }
        
        return event;
    }

    public Event rejectEvent(Long eventId) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null) {
            return null;
        }
        
        releaseBudget(eventId);
        
        event.setStatus(Event.EventStatus.DRAFT);
        event.setUpdatedAt(LocalDateTime.now());
        
        return event;
    }

    public Event cancelEvent(Long eventId, BigDecimal breachFee) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null || event.getStatus() == Event.EventStatus.COMPLETED || event.getStatus() == Event.EventStatus.CANCELLED) {
            return null;
        }
        
        List<Supplier> suppliers = supplierService.getSuppliersByEventId(eventId);
        for (Supplier supplier : suppliers) {
            if (supplier.getStatus() == Supplier.SupplierStatus.IN_SERVICE || supplier.getStatus() == Supplier.SupplierStatus.APPROVED) {
                supplier.setStatus(Supplier.SupplierStatus.BREACH);
                supplier.setActualPrice(breachFee);
                supplier.setUpdatedAt(LocalDateTime.now());
            }
        }
        
        releaseBudget(eventId);
        
        event.setStatus(Event.EventStatus.CANCELLED);
        event.setUpdatedAt(LocalDateTime.now());
        
        return event;
    }

    public Event startEvent(Long eventId) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null || event.getStatus() != Event.EventStatus.APPROVED) {
            return null;
        }
        
        event.setStatus(Event.EventStatus.ONGOING);
        event.setUpdatedAt(LocalDateTime.now());
        
        List<Supplier> suppliers = supplierService.getSuppliersByEventId(eventId);
        for (Supplier supplier : suppliers) {
            if (supplier.getStatus() == Supplier.SupplierStatus.APPROVED) {
                supplier.setStatus(Supplier.SupplierStatus.IN_SERVICE);
                supplier.setUpdatedAt(LocalDateTime.now());
            }
        }
        
        return event;
    }

    public Event completeEvent(Long eventId) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null || event.getStatus() != Event.EventStatus.ONGOING) {
            return null;
        }
        
        event.setStatus(Event.EventStatus.COMPLETED);
        event.setUpdatedAt(LocalDateTime.now());
        
        List<Supplier> suppliers = supplierService.getSuppliersByEventId(eventId);
        for (Supplier supplier : suppliers) {
            if (supplier.getStatus() == Supplier.SupplierStatus.IN_SERVICE) {
                supplier.setStatus(Supplier.SupplierStatus.COMPLETED);
                supplier.setUpdatedAt(LocalDateTime.now());
            }
        }
        
        return event;
    }

    public void calculateAndOccupyBudget(Long eventId) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null) {
            return;
        }
        
        BigDecimal totalEstimated = calculateTotalEstimatedCost(eventId);
        
        if (totalEstimated.compareTo(event.getTotalBudget()) > 0) {
            throw new RuntimeException("预估总费用超过活动预算限制");
        }
        
        event.setOccupiedBudget(totalEstimated);
        event.setUpdatedAt(LocalDateTime.now());
    }

    public BigDecimal calculateTotalEstimatedCost(Long eventId) {
        BigDecimal total = BigDecimal.ZERO;
        
        List<Supplier> suppliers = supplierService.getSuppliersByEventId(eventId);
        for (Supplier supplier : suppliers) {
            if (supplier.getQuotedPrice() != null) {
                total = total.add(supplier.getQuotedPrice());
            }
        }
        
        for (Material material : inMemoryStore.getMaterials().values()) {
            if (material.getEventId().equals(eventId) && material.getTotalPrice() != null) {
                total = total.add(material.getTotalPrice());
            }
        }
        
        return total;
    }

    public void recalculateBudgetOnSupplierQuoteChange(Long supplierId) {
        Supplier supplier = inMemoryStore.getSuppliers().get(supplierId);
        if (supplier == null) {
            return;
        }
        
        Long eventId = supplier.getEventId();
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null) {
            return;
        }
        
        BigDecimal newTotal = calculateTotalEstimatedCost(eventId);
        
        if (newTotal.compareTo(event.getTotalBudget()) > 0) {
            throw new RuntimeException("供应商报价变更后，总预估费用超过活动预算限制");
        }
        
        event.setOccupiedBudget(newTotal);
        event.setUpdatedAt(LocalDateTime.now());
    }

    public void releaseBudget(Long eventId) {
        Event event = inMemoryStore.getEvents().get(eventId);
        if (event == null) {
            return;
        }
        
        event.setOccupiedBudget(BigDecimal.ZERO);
        event.setUpdatedAt(LocalDateTime.now());
    }

    private void generateSupplierServiceOrders(Long eventId) {
        List<Supplier> suppliers = supplierService.getSuppliersByEventId(eventId);
        for (Supplier supplier : suppliers) {
            serviceOrderService.createServiceOrder(eventId, supplier.getId());
        }
    }

    public List<Event> getEventsByStatus(Event.EventStatus status) {
        return inMemoryStore.getEvents().values().stream()
                .filter(e -> e.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Event> getOngoingEvents() {
        return inMemoryStore.getEvents().values().stream()
                .filter(e -> e.getStatus() == Event.EventStatus.ONGOING)
                .collect(Collectors.toList());
    }

    public List<Event> getCompletedEvents() {
        return inMemoryStore.getEvents().values().stream()
                .filter(e -> e.getStatus() == Event.EventStatus.COMPLETED)
                .collect(Collectors.toList());
    }

    public boolean deleteEvent(Long id) {
        Event event = inMemoryStore.getEvents().get(id);
        if (event == null) {
            return false;
        }
        
        if (event.getStatus() != Event.EventStatus.DRAFT && event.getStatus() != Event.EventStatus.CANCELLED) {
            return false;
        }
        
        inMemoryStore.getEvents().remove(id);
        return true;
    }
}
