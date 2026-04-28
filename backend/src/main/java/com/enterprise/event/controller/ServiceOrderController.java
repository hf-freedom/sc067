package com.enterprise.event.controller;

import com.enterprise.event.entity.ServiceOrder;
import com.enterprise.event.service.ServiceOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-orders")
@CrossOrigin(origins = "http://localhost:3004")
public class ServiceOrderController {

    @Autowired
    private ServiceOrderService serviceOrderService;

    @GetMapping
    public List<ServiceOrder> getAllServiceOrders() {
        return serviceOrderService.getAllServiceOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceOrder> getServiceOrderById(@PathVariable Long id) {
        ServiceOrder serviceOrder = serviceOrderService.getServiceOrderById(id);
        if (serviceOrder == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(serviceOrder);
    }

    @GetMapping("/event/{eventId}")
    public List<ServiceOrder> getServiceOrdersByEventId(@PathVariable Long eventId) {
        return serviceOrderService.getServiceOrdersByEventId(eventId);
    }

    @GetMapping("/supplier/{supplierId}")
    public List<ServiceOrder> getServiceOrdersBySupplierId(@PathVariable Long supplierId) {
        return serviceOrderService.getServiceOrdersBySupplierId(supplierId);
    }

    @GetMapping("/status/{status}")
    public List<ServiceOrder> getServiceOrdersByStatus(@PathVariable ServiceOrder.ServiceOrderStatus status) {
        return serviceOrderService.getServiceOrdersByStatus(status);
    }

    @PostMapping
    public ResponseEntity<ServiceOrder> createServiceOrder(@RequestBody Map<String, Long> body) {
        try {
            Long eventId = body.get("eventId");
            Long supplierId = body.get("supplierId");
            ServiceOrder serviceOrder = serviceOrderService.createServiceOrder(eventId, supplierId);
            return ResponseEntity.ok(serviceOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceOrder> updateServiceOrder(@PathVariable Long id, @RequestBody ServiceOrder serviceOrder) {
        ServiceOrder updated = serviceOrderService.updateServiceOrder(id, serviceOrder);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ServiceOrder> confirmServiceOrder(@PathVariable Long id) {
        try {
            ServiceOrder confirmed = serviceOrderService.confirmServiceOrder(id);
            if (confirmed == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(confirmed);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<ServiceOrder> startService(@PathVariable Long id) {
        try {
            ServiceOrder started = serviceOrderService.startService(id);
            if (started == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(started);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ServiceOrder> completeService(@PathVariable Long id) {
        try {
            ServiceOrder completed = serviceOrderService.completeService(id);
            if (completed == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(completed);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ServiceOrder> cancelServiceOrder(@PathVariable Long id) {
        try {
            ServiceOrder cancelled = serviceOrderService.cancelServiceOrder(id);
            if (cancelled == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(cancelled);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
