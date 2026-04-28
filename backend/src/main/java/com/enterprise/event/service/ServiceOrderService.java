package com.enterprise.event.service;

import com.enterprise.event.entity.Event;
import com.enterprise.event.entity.ServiceOrder;
import com.enterprise.event.entity.Supplier;
import com.enterprise.event.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServiceOrderService {

    @Autowired
    private InMemoryStore inMemoryStore;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private EventService eventService;

    public List<ServiceOrder> getAllServiceOrders() {
        return new ArrayList<>(inMemoryStore.getServiceOrders().values());
    }

    public ServiceOrder getServiceOrderById(Long id) {
        return inMemoryStore.getServiceOrders().get(id);
    }

    public List<ServiceOrder> getServiceOrdersByEventId(Long eventId) {
        return inMemoryStore.getServiceOrders().values().stream()
                .filter(so -> eventId.equals(so.getEventId()))
                .collect(Collectors.toList());
    }

    public List<ServiceOrder> getServiceOrdersBySupplierId(Long supplierId) {
        return inMemoryStore.getServiceOrders().values().stream()
                .filter(so -> supplierId.equals(so.getSupplierId()))
                .collect(Collectors.toList());
    }

    public List<ServiceOrder> getServiceOrdersByStatus(ServiceOrder.ServiceOrderStatus status) {
        return inMemoryStore.getServiceOrders().values().stream()
                .filter(so -> so.getStatus() == status)
                .collect(Collectors.toList());
    }

    public ServiceOrder createServiceOrder(Long eventId, Long supplierId) {
        Event event = eventService.getEventById(eventId);
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        Supplier supplier = supplierService.getSupplierById(supplierId);
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }
        
        ServiceOrder serviceOrder = new ServiceOrder();
        serviceOrder.setId(inMemoryStore.generateServiceOrderId());
        serviceOrder.setOrderNo(generateOrderNo());
        serviceOrder.setEventId(eventId);
        serviceOrder.setSupplierId(supplierId);
        serviceOrder.setQuotedAmount(supplier.getQuotedPrice());
        serviceOrder.setStatus(ServiceOrder.ServiceOrderStatus.CONFIRMED);
        serviceOrder.setServiceStartTime(event.getStartTime());
        serviceOrder.setServiceEndTime(event.getEndTime());
        serviceOrder.setCreatedAt(LocalDateTime.now());
        serviceOrder.setUpdatedAt(LocalDateTime.now());
        
        inMemoryStore.getServiceOrders().put(serviceOrder.getId(), serviceOrder);
        
        return serviceOrder;
    }

    public ServiceOrder updateServiceOrder(Long id, ServiceOrder updatedServiceOrder) {
        ServiceOrder existing = inMemoryStore.getServiceOrders().get(id);
        if (existing == null) {
            return null;
        }
        
        existing.setQuotedAmount(updatedServiceOrder.getQuotedAmount());
        existing.setActualAmount(updatedServiceOrder.getActualAmount());
        existing.setServiceStartTime(updatedServiceOrder.getServiceStartTime());
        existing.setServiceEndTime(updatedServiceOrder.getServiceEndTime());
        existing.setServiceItems(updatedServiceOrder.getServiceItems());
        existing.setRemarks(updatedServiceOrder.getRemarks());
        existing.setUpdatedAt(LocalDateTime.now());
        
        return existing;
    }

    public ServiceOrder confirmServiceOrder(Long serviceOrderId) {
        ServiceOrder serviceOrder = inMemoryStore.getServiceOrders().get(serviceOrderId);
        if (serviceOrder == null) {
            return null;
        }
        
        if (serviceOrder.getStatus() != ServiceOrder.ServiceOrderStatus.PENDING) {
            throw new RuntimeException("服务单状态不允许确认");
        }
        
        serviceOrder.setStatus(ServiceOrder.ServiceOrderStatus.CONFIRMED);
        serviceOrder.setUpdatedAt(LocalDateTime.now());
        
        return serviceOrder;
    }

    public ServiceOrder startService(Long serviceOrderId) {
        ServiceOrder serviceOrder = inMemoryStore.getServiceOrders().get(serviceOrderId);
        if (serviceOrder == null) {
            return null;
        }
        
        if (serviceOrder.getStatus() != ServiceOrder.ServiceOrderStatus.CONFIRMED) {
            throw new RuntimeException("服务单状态不允许开始服务");
        }
        
        serviceOrder.setStatus(ServiceOrder.ServiceOrderStatus.IN_SERVICE);
        serviceOrder.setUpdatedAt(LocalDateTime.now());
        
        return serviceOrder;
    }

    public ServiceOrder completeService(Long serviceOrderId) {
        ServiceOrder serviceOrder = inMemoryStore.getServiceOrders().get(serviceOrderId);
        if (serviceOrder == null) {
            return null;
        }
        
        if (serviceOrder.getStatus() != ServiceOrder.ServiceOrderStatus.IN_SERVICE) {
            throw new RuntimeException("服务单状态不允许完成");
        }
        
        serviceOrder.setStatus(ServiceOrder.ServiceOrderStatus.COMPLETED);
        serviceOrder.setUpdatedAt(LocalDateTime.now());
        
        return serviceOrder;
    }

    public ServiceOrder cancelServiceOrder(Long serviceOrderId) {
        ServiceOrder serviceOrder = inMemoryStore.getServiceOrders().get(serviceOrderId);
        if (serviceOrder == null) {
            return null;
        }
        
        if (serviceOrder.getStatus() == ServiceOrder.ServiceOrderStatus.IN_SERVICE) {
            throw new RuntimeException("服务进行中无法取消");
        }
        
        serviceOrder.setStatus(ServiceOrder.ServiceOrderStatus.CANCELLED);
        serviceOrder.setUpdatedAt(LocalDateTime.now());
        
        return serviceOrder;
    }

    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        return "SO" + timestamp + String.format("%04d", (int) (Math.random() * 10000));
    }
}
