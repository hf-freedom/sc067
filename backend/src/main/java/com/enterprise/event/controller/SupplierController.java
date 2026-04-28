package com.enterprise.event.controller;

import com.enterprise.event.entity.Supplier;
import com.enterprise.event.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = "http://localhost:3004")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @GetMapping
    public List<Supplier> getAllSuppliers() {
        return supplierService.getAllSuppliers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Supplier> getSupplierById(@PathVariable Long id) {
        Supplier supplier = supplierService.getSupplierById(id);
        if (supplier == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(supplier);
    }

    @GetMapping("/event/{eventId}")
    public List<Supplier> getSuppliersByEventId(@PathVariable Long eventId) {
        return supplierService.getSuppliersByEventId(eventId);
    }

    @GetMapping("/type/{serviceType}")
    public List<Supplier> getSuppliersByServiceType(@PathVariable Supplier.ServiceType serviceType) {
        return supplierService.getSuppliersByServiceType(serviceType);
    }

    @GetMapping("/status/{status}")
    public List<Supplier> getSuppliersByStatus(@PathVariable Supplier.SupplierStatus status) {
        return supplierService.getSuppliersByStatus(status);
    }

    @PostMapping
    public Supplier createSupplier(@RequestBody Supplier supplier) {
        return supplierService.createSupplier(supplier);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Supplier> updateSupplier(@PathVariable Long id, @RequestBody Supplier supplier) {
        try {
            Supplier updated = supplierService.updateSupplier(id, supplier);
            if (updated == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteSupplier(@PathVariable Long id) {
        boolean deleted = supplierService.deleteSupplier(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", deleted);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/quote")
    public ResponseEntity<Supplier> updateQuote(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            BigDecimal newQuote = new BigDecimal(body.get("newQuote"));
            Supplier updated = supplierService.updateQuote(id, newQuote);
            if (updated == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/rating")
    public ResponseEntity<Supplier> updateRating(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        try {
            Integer rating = body.get("rating");
            Supplier updated = supplierService.updateRating(id, rating);
            if (updated == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Supplier> updateStatus(@PathVariable Long id, @RequestBody Map<String, Supplier.SupplierStatus> body) {
        Supplier updated = supplierService.updateStatus(id, body.get("status"));
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/approved")
    public List<Supplier> getApprovedSuppliers() {
        return supplierService.getApprovedSuppliers();
    }

    @GetMapping("/rating/{minRating}")
    public List<Supplier> getSuppliersWithRating(@PathVariable Integer minRating) {
        return supplierService.getSuppliersWithRating(minRating);
    }
}
