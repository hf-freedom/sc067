package com.enterprise.event.service;

import com.enterprise.event.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private EventService eventService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private ParticipantService participantService;

    @Autowired
    private ExpenseFormService expenseFormService;

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        
        List<Event> allEvents = eventService.getAllEvents();
        
        stats.put("totalEvents", allEvents.size());
        stats.put("draftEvents", (int) allEvents.stream().filter(e -> e.getStatus() == Event.EventStatus.DRAFT).count());
        stats.put("pendingApprovalEvents", (int) allEvents.stream().filter(e -> e.getStatus() == Event.EventStatus.PENDING_APPROVAL).count());
        stats.put("approvedEvents", (int) allEvents.stream().filter(e -> e.getStatus() == Event.EventStatus.APPROVED).count());
        stats.put("ongoingEvents", (int) allEvents.stream().filter(e -> e.getStatus() == Event.EventStatus.ONGOING).count());
        stats.put("completedEvents", (int) allEvents.stream().filter(e -> e.getStatus() == Event.EventStatus.COMPLETED).count());
        stats.put("cancelledEvents", (int) allEvents.stream().filter(e -> e.getStatus() == Event.EventStatus.CANCELLED).count());
        
        List<Supplier> allSuppliers = supplierService.getAllSuppliers();
        stats.put("totalSuppliers", allSuppliers.size());
        stats.put("approvedSuppliers", (int) allSuppliers.stream().filter(s -> 
            s.getStatus() == Supplier.SupplierStatus.APPROVED || 
            s.getStatus() == Supplier.SupplierStatus.IN_SERVICE ||
            s.getStatus() == Supplier.SupplierStatus.COMPLETED
        ).count());
        
        List<Participant> allParticipants = participantService.getAllParticipants();
        stats.put("totalParticipants", allParticipants.size());
        stats.put("checkedInParticipants", (int) allParticipants.stream().filter(Participant::isCheckedIn).count());
        
        List<ExpenseForm> allExpenseForms = expenseFormService.getAllExpenseForms();
        stats.put("totalExpenseForms", allExpenseForms.size());
        stats.put("pendingExpenseForms", (int) allExpenseForms.stream().filter(ef -> 
            ef.getStatus() == ExpenseForm.ExpenseFormStatus.PENDING_REVIEW ||
            ef.getStatus() == ExpenseForm.ExpenseFormStatus.OVER_BUDGET ||
            ef.getStatus() == ExpenseForm.ExpenseFormStatus.REVIEWING
        ).count());
        
        BigDecimal totalBudget = allEvents.stream()
                .map(Event::getTotalBudget)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalBudget", totalBudget);
        
        BigDecimal occupiedBudget = allEvents.stream()
                .map(Event::getOccupiedBudget)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("occupiedBudget", occupiedBudget);
        
        return stats;
    }

    public List<Map<String, Object>> getEventBudgetReport() {
        List<Event> events = eventService.getAllEvents();
        return events.stream().map(event -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("eventId", event.getId());
            row.put("theme", event.getTheme());
            row.put("status", event.getStatus());
            row.put("totalBudget", event.getTotalBudget());
            row.put("occupiedBudget", event.getOccupiedBudget());
            row.put("expectedParticipants", event.getExpectedParticipants());
            row.put("registeredParticipants", event.getRegisteredParticipants());
            row.put("checkInCount", participantService.getCheckInCount(event.getId()));
            row.put("startTime", event.getStartTime());
            row.put("endTime", event.getEndTime());
            
            if (event.getTotalBudget() != null && event.getTotalBudget().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal usageRate = event.getOccupiedBudget() != null 
                    ? event.getOccupiedBudget().multiply(new BigDecimal("100")).divide(event.getTotalBudget(), 2, BigDecimal.ROUND_HALF_UP)
                    : BigDecimal.ZERO;
                row.put("budgetUsageRate", usageRate + "%");
            } else {
                row.put("budgetUsageRate", "0%");
            }
            
            return row;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getSupplierPerformanceReport() {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        return suppliers.stream().map(supplier -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("supplierId", supplier.getId());
            row.put("name", supplier.getName());
            row.put("serviceType", supplier.getServiceType());
            row.put("status", supplier.getStatus());
            row.put("quotedPrice", supplier.getQuotedPrice());
            row.put("actualPrice", supplier.getActualPrice());
            row.put("rating", supplier.getRating());
            row.put("contactPerson", supplier.getContactPerson());
            row.put("contactPhone", supplier.getContactPhone());
            
            Event event = eventService.getEventById(supplier.getEventId());
            if (event != null) {
                row.put("eventName", event.getTheme());
            }
            
            return row;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getExpenseReport() {
        List<ExpenseForm> expenseForms = expenseFormService.getAllExpenseForms();
        return expenseForms.stream().map(expenseForm -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("expenseFormId", expenseForm.getId());
            row.put("formNo", expenseForm.getFormNo());
            row.put("status", expenseForm.getStatus());
            row.put("quotedAmount", expenseForm.getQuotedAmount());
            row.put("claimedAmount", expenseForm.getClaimedAmount());
            row.put("approvedAmount", expenseForm.getApprovedAmount());
            row.put("submittedAt", expenseForm.getSubmittedAt());
            row.put("reviewComment", expenseForm.getReviewComment());
            
            Event event = eventService.getEventById(expenseForm.getEventId());
            if (event != null) {
                row.put("eventName", event.getTheme());
                row.put("eventBudget", event.getTotalBudget());
            }
            
            Supplier supplier = supplierService.getSupplierById(expenseForm.getSupplierId());
            if (supplier != null) {
                row.put("supplierName", supplier.getName());
                row.put("supplierType", supplier.getServiceType());
            }
            
            return row;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAttendanceReport() {
        List<Event> events = eventService.getAllEvents();
        return events.stream().map(event -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("eventId", event.getId());
            row.put("theme", event.getTheme());
            row.put("status", event.getStatus());
            row.put("expectedParticipants", event.getExpectedParticipants());
            
            int registeredCount = participantService.getRegisteredCount(event.getId());
            int checkInCount = participantService.getCheckInCount(event.getId());
            
            row.put("registeredCount", registeredCount);
            row.put("checkInCount", checkInCount);
            row.put("notCheckedInCount", registeredCount - checkInCount);
            
            if (registeredCount > 0) {
                double checkInRate = (double) checkInCount / registeredCount * 100;
                row.put("checkInRate", String.format("%.2f%%", checkInRate));
            } else {
                row.put("checkInRate", "0%");
            }
            
            List<Participant> participants = participantService.getParticipantsByEventId(event.getId());
            row.put("participants", participants.stream().map(p -> {
                Map<String, Object> pMap = new LinkedHashMap<>();
                pMap.put("id", p.getId());
                pMap.put("name", p.getName());
                pMap.put("phone", p.getPhone());
                pMap.put("status", p.getStatus());
                pMap.put("checkedIn", p.isCheckedIn());
                pMap.put("checkInTime", p.getCheckInTime());
                return pMap;
            }).collect(Collectors.toList()));
            
            return row;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getMaterialReport() {
        List<Material> materials = materialService.getAllMaterials();
        return materials.stream().map(material -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("materialId", material.getId());
            row.put("name", material.getName());
            row.put("type", material.getType());
            row.put("status", material.getStatus());
            row.put("unitPrice", material.getUnitPrice());
            row.put("quantity", material.getQuantity());
            row.put("totalPrice", material.getTotalPrice());
            row.put("description", material.getDescription());
            
            Event event = eventService.getEventById(material.getEventId());
            if (event != null) {
                row.put("eventName", event.getTheme());
            }
            
            Supplier supplier = supplierService.getSupplierById(material.getSupplierId());
            if (supplier != null) {
                row.put("supplierName", supplier.getName());
            }
            
            return row;
        }).collect(Collectors.toList());
    }

    public Map<String, Object> getBudgetSummaryReport() {
        Map<String, Object> summary = new LinkedHashMap<>();
        
        List<Event> allEvents = eventService.getAllEvents();
        
        summary.put("totalBudget", allEvents.stream()
                .map(Event::getTotalBudget)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        summary.put("approvedBudget", allEvents.stream()
                .filter(e -> e.getStatus() == Event.EventStatus.APPROVED || 
                        e.getStatus() == Event.EventStatus.ONGOING ||
                        e.getStatus() == Event.EventStatus.COMPLETED)
                .map(Event::getTotalBudget)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        summary.put("occupiedBudget", allEvents.stream()
                .map(Event::getOccupiedBudget)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        List<ExpenseForm> allExpenseForms = expenseFormService.getAllExpenseForms();
        summary.put("totalClaimedAmount", allExpenseForms.stream()
                .map(ExpenseForm::getClaimedAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        summary.put("totalApprovedAmount", allExpenseForms.stream()
                .map(ExpenseForm::getApprovedAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        List<Supplier> allSuppliers = supplierService.getAllSuppliers();
        summary.put("totalQuotedAmount", allSuppliers.stream()
                .map(Supplier::getQuotedPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        Map<String, BigDecimal> budgetByStatus = new LinkedHashMap<>();
        for (Event.EventStatus status : Event.EventStatus.values()) {
            BigDecimal total = allEvents.stream()
                    .filter(e -> e.getStatus() == status)
                    .map(Event::getTotalBudget)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (total.compareTo(BigDecimal.ZERO) > 0) {
                budgetByStatus.put(status.name(), total);
            }
        }
        summary.put("budgetByStatus", budgetByStatus);
        
        return summary;
    }
}
