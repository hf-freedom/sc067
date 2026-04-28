package com.enterprise.event.service;

import com.enterprise.event.entity.Supplier;
import com.enterprise.event.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupplierService {

    @Autowired
    private InMemoryStore inMemoryStore;

    @Autowired
    private EventService eventService;

    public List<Supplier> getAllSuppliers() {
        return new ArrayList<>(inMemoryStore.getSuppliers().values());
    }

    public Supplier getSupplierById(Long id) {
        return inMemoryStore.getSuppliers().get(id);
    }

    public List<Supplier> getSuppliersByEventId(Long eventId) {
        return inMemoryStore.getSuppliers().values().stream()
                .filter(s -> eventId.equals(s.getEventId()))
                .collect(Collectors.toList());
    }

    public List<Supplier> getSuppliersByServiceType(Supplier.ServiceType serviceType) {
        return inMemoryStore.getSuppliers().values().stream()
                .filter(s -> s.getServiceType() == serviceType)
                .collect(Collectors.toList());
    }

    public List<Supplier> getSuppliersByStatus(Supplier.SupplierStatus status) {
        return inMemoryStore.getSuppliers().values().stream()
                .filter(s -> s.getStatus() == status)
                .collect(Collectors.toList());
    }

    public Supplier createSupplier(Supplier supplier) {
        supplier.setId(inMemoryStore.generateSupplierId());
        supplier.setCreatedAt(LocalDateTime.now());
        supplier.setUpdatedAt(LocalDateTime.now());
        supplier.setStatus(Supplier.SupplierStatus.PENDING);
        
        if (supplier.getRating() == null) {
            supplier.setRating(0);
        }
        
        inMemoryStore.getSuppliers().put(supplier.getId(), supplier);
        return supplier;
    }

    public Supplier updateSupplier(Long id, Supplier updatedSupplier) {
        Supplier existing = inMemoryStore.getSuppliers().get(id);
        if (existing == null) {
            return null;
        }
        
        boolean quoteChanged = !existing.getQuotedPrice().equals(updatedSupplier.getQuotedPrice());
        
        existing.setName(updatedSupplier.getName());
        existing.setServiceType(updatedSupplier.getServiceType());
        existing.setQuotedPrice(updatedSupplier.getQuotedPrice());
        existing.setRating(updatedSupplier.getRating());
        existing.setContactPerson(updatedSupplier.getContactPerson());
        existing.setContactPhone(updatedSupplier.getContactPhone());
        existing.setUpdatedAt(LocalDateTime.now());
        
        if (quoteChanged && existing.getEventId() != null) {
            eventService.recalculateBudgetOnSupplierQuoteChange(existing.getId());
        }
        
        return existing;
    }

    public Supplier updateQuote(Long supplierId, BigDecimal newQuote) {
        Supplier supplier = inMemoryStore.getSuppliers().get(supplierId);
        if (supplier == null) {
            return null;
        }
        
        if (!supplier.getQuotedPrice().equals(newQuote)) {
            supplier.setQuotedPrice(newQuote);
            supplier.setUpdatedAt(LocalDateTime.now());
            
            if (supplier.getEventId() != null) {
                eventService.recalculateBudgetOnSupplierQuoteChange(supplierId);
            }
        }
        
        return supplier;
    }

    public Supplier updateRating(Long supplierId, Integer rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("评分必须在0-5之间");
        }
        
        Supplier supplier = inMemoryStore.getSuppliers().get(supplierId);
        if (supplier == null) {
            return null;
        }
        
        supplier.setRating(rating);
        supplier.setUpdatedAt(LocalDateTime.now());
        
        return supplier;
    }

    public Supplier updateStatus(Long supplierId, Supplier.SupplierStatus status) {
        Supplier supplier = inMemoryStore.getSuppliers().get(supplierId);
        if (supplier == null) {
            return null;
        }
        
        supplier.setStatus(status);
        supplier.setUpdatedAt(LocalDateTime.now());
        
        return supplier;
    }

    public boolean deleteSupplier(Long id) {
        Supplier supplier = inMemoryStore.getSuppliers().get(id);
        if (supplier == null) {
            return false;
        }
        
        if (supplier.getStatus() == Supplier.SupplierStatus.IN_SERVICE ||
            supplier.getStatus() == Supplier.SupplierStatus.APPROVED) {
            return false;
        }
        
        inMemoryStore.getSuppliers().remove(id);
        return true;
    }

    public List<Supplier> getApprovedSuppliers() {
        return inMemoryStore.getSuppliers().values().stream()
                .filter(s -> s.getStatus() == Supplier.SupplierStatus.APPROVED ||
                        s.getStatus() == Supplier.SupplierStatus.IN_SERVICE ||
                        s.getStatus() == Supplier.SupplierStatus.COMPLETED)
                .collect(Collectors.toList());
    }

    public List<Supplier> getSuppliersWithRating(Integer minRating) {
        return inMemoryStore.getSuppliers().values().stream()
                .filter(s -> s.getRating() >= minRating)
                .collect(Collectors.toList());
    }
}
