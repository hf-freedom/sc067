package com.enterprise.event.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Event {
    private Long id;
    private String theme;
    private BigDecimal totalBudget;
    private BigDecimal occupiedBudget;
    private Integer expectedParticipants;
    private Integer registeredParticipants;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private EventStatus status;
    private List<Long> materialIds;
    private List<Long> supplierIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Event() {
        this.materialIds = new ArrayList<>();
        this.supplierIds = new ArrayList<>();
        this.occupiedBudget = BigDecimal.ZERO;
        this.registeredParticipants = 0;
        this.status = EventStatus.DRAFT;
    }

    public enum EventStatus {
        DRAFT, PENDING_APPROVAL, APPROVED, ONGOING, COMPLETED, CANCELLED
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public BigDecimal getTotalBudget() { return totalBudget; }
    public void setTotalBudget(BigDecimal totalBudget) { this.totalBudget = totalBudget; }
    public BigDecimal getOccupiedBudget() { return occupiedBudget; }
    public void setOccupiedBudget(BigDecimal occupiedBudget) { this.occupiedBudget = occupiedBudget; }
    public Integer getExpectedParticipants() { return expectedParticipants; }
    public void setExpectedParticipants(Integer expectedParticipants) { this.expectedParticipants = expectedParticipants; }
    public Integer getRegisteredParticipants() { return registeredParticipants; }
    public void setRegisteredParticipants(Integer registeredParticipants) { this.registeredParticipants = registeredParticipants; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
    public List<Long> getMaterialIds() { return materialIds; }
    public void setMaterialIds(List<Long> materialIds) { this.materialIds = materialIds; }
    public List<Long> getSupplierIds() { return supplierIds; }
    public void setSupplierIds(List<Long> supplierIds) { this.supplierIds = supplierIds; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
