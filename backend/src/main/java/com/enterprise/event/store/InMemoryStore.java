package com.enterprise.event.store;

import com.enterprise.event.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStore {
    private final AtomicLong eventIdGenerator = new AtomicLong(1);
    private final AtomicLong supplierIdGenerator = new AtomicLong(1);
    private final AtomicLong materialIdGenerator = new AtomicLong(1);
    private final AtomicLong participantIdGenerator = new AtomicLong(1);
    private final AtomicLong serviceOrderIdGenerator = new AtomicLong(1);
    private final AtomicLong expenseFormIdGenerator = new AtomicLong(1);

    private final Map<Long, Event> events = new ConcurrentHashMap<>();
    private final Map<Long, Supplier> suppliers = new ConcurrentHashMap<>();
    private final Map<Long, Material> materials = new ConcurrentHashMap<>();
    private final Map<Long, Participant> participants = new ConcurrentHashMap<>();
    private final Map<Long, ServiceOrder> serviceOrders = new ConcurrentHashMap<>();
    private final Map<Long, ExpenseForm> expenseForms = new ConcurrentHashMap<>();

    public InMemoryStore() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        Event event1 = new Event();
        event1.setId(eventIdGenerator.getAndIncrement());
        event1.setTheme("2024年度客户答谢会");
        event1.setTotalBudget(new BigDecimal("100000"));
        event1.setOccupiedBudget(BigDecimal.ZERO);
        event1.setExpectedParticipants(100);
        event1.setRegisteredParticipants(0);
        event1.setStartTime(LocalDateTime.now().plusDays(30));
        event1.setEndTime(LocalDateTime.now().plusDays(30).plusHours(4));
        event1.setStatus(Event.EventStatus.DRAFT);
        event1.setCreatedAt(LocalDateTime.now());
        event1.setUpdatedAt(LocalDateTime.now());
        events.put(event1.getId(), event1);

        Event event2 = new Event();
        event2.setId(eventIdGenerator.getAndIncrement());
        event2.setTheme("新产品发布会");
        event2.setTotalBudget(new BigDecimal("200000"));
        event2.setOccupiedBudget(BigDecimal.ZERO);
        event2.setExpectedParticipants(200);
        event2.setRegisteredParticipants(0);
        event2.setStartTime(LocalDateTime.now().plusDays(60));
        event2.setEndTime(LocalDateTime.now().plusDays(60).plusHours(6));
        event2.setStatus(Event.EventStatus.DRAFT);
        event2.setCreatedAt(LocalDateTime.now());
        event2.setUpdatedAt(LocalDateTime.now());
        events.put(event2.getId(), event2);

        Supplier supplier1 = new Supplier();
        supplier1.setId(supplierIdGenerator.getAndIncrement());
        supplier1.setName("丰盛餐饮服务公司");
        supplier1.setServiceType(Supplier.ServiceType.CATERING);
        supplier1.setQuotedPrice(new BigDecimal("30000"));
        supplier1.setRating(4);
        supplier1.setStatus(Supplier.SupplierStatus.PENDING);
        supplier1.setContactPerson("张经理");
        supplier1.setContactPhone("13800138001");
        supplier1.setEventId(event1.getId());
        supplier1.setCreatedAt(LocalDateTime.now());
        supplier1.setUpdatedAt(LocalDateTime.now());
        suppliers.put(supplier1.getId(), supplier1);

        Supplier supplier2 = new Supplier();
        supplier2.setId(supplierIdGenerator.getAndIncrement());
        supplier2.setName("豪华会议中心");
        supplier2.setServiceType(Supplier.ServiceType.VENUE);
        supplier2.setQuotedPrice(new BigDecimal("50000"));
        supplier2.setRating(5);
        supplier2.setStatus(Supplier.SupplierStatus.PENDING);
        supplier2.setContactPerson("李经理");
        supplier2.setContactPhone("13800138002");
        supplier2.setEventId(event1.getId());
        supplier2.setCreatedAt(LocalDateTime.now());
        supplier2.setUpdatedAt(LocalDateTime.now());
        suppliers.put(supplier2.getId(), supplier2);

        Supplier supplier3 = new Supplier();
        supplier3.setId(supplierIdGenerator.getAndIncrement());
        supplier3.setName("精美礼品定制");
        supplier3.setServiceType(Supplier.ServiceType.GIFT);
        supplier3.setQuotedPrice(new BigDecimal("20000"));
        supplier3.setRating(4);
        supplier3.setStatus(Supplier.SupplierStatus.PENDING);
        supplier3.setContactPerson("王经理");
        supplier3.setContactPhone("13800138003");
        supplier3.setEventId(event2.getId());
        supplier3.setCreatedAt(LocalDateTime.now());
        supplier3.setUpdatedAt(LocalDateTime.now());
        suppliers.put(supplier3.getId(), supplier3);
    }

    public long generateEventId() { return eventIdGenerator.getAndIncrement(); }
    public long generateSupplierId() { return supplierIdGenerator.getAndIncrement(); }
    public long generateMaterialId() { return materialIdGenerator.getAndIncrement(); }
    public long generateParticipantId() { return participantIdGenerator.getAndIncrement(); }
    public long generateServiceOrderId() { return serviceOrderIdGenerator.getAndIncrement(); }
    public long generateExpenseFormId() { return expenseFormIdGenerator.getAndIncrement(); }

    public Map<Long, Event> getEvents() { return events; }
    public Map<Long, Supplier> getSuppliers() { return suppliers; }
    public Map<Long, Material> getMaterials() { return materials; }
    public Map<Long, Participant> getParticipants() { return participants; }
    public Map<Long, ServiceOrder> getServiceOrders() { return serviceOrders; }
    public Map<Long, ExpenseForm> getExpenseForms() { return expenseForms; }
}
