package com.enterprise.event.service;

import com.enterprise.event.entity.Event;
import com.enterprise.event.entity.ExpenseForm;
import com.enterprise.event.entity.Supplier;
import com.enterprise.event.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseFormService {

    @Autowired
    private InMemoryStore inMemoryStore;

    @Autowired
    private EventService eventService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private ParticipantService participantService;

    @Autowired
    private MaterialService materialService;

    public List<ExpenseForm> getAllExpenseForms() {
        return new ArrayList<>(inMemoryStore.getExpenseForms().values());
    }

    public ExpenseForm getExpenseFormById(Long id) {
        return inMemoryStore.getExpenseForms().get(id);
    }

    public List<ExpenseForm> getExpenseFormsByEventId(Long eventId) {
        return inMemoryStore.getExpenseForms().values().stream()
                .filter(ef -> eventId.equals(ef.getEventId()))
                .collect(Collectors.toList());
    }

    public List<ExpenseForm> getExpenseFormsBySupplierId(Long supplierId) {
        return inMemoryStore.getExpenseForms().values().stream()
                .filter(ef -> supplierId.equals(ef.getSupplierId()))
                .collect(Collectors.toList());
    }

    public List<ExpenseForm> getExpenseFormsByStatus(ExpenseForm.ExpenseFormStatus status) {
        return inMemoryStore.getExpenseForms().values().stream()
                .filter(ef -> ef.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<ExpenseForm> getOverBudgetExpenseForms() {
        return inMemoryStore.getExpenseForms().values().stream()
                .filter(ef -> ef.getStatus() == ExpenseForm.ExpenseFormStatus.OVER_BUDGET ||
                        ef.getStatus() == ExpenseForm.ExpenseFormStatus.REVIEWING)
                .collect(Collectors.toList());
    }

    public ExpenseForm createExpenseForm(ExpenseForm expenseForm) {
        Event event = eventService.getEventById(expenseForm.getEventId());
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        if (event.getStatus() != Event.EventStatus.COMPLETED) {
            throw new RuntimeException("活动未完成，无法提交费用单");
        }
        
        Supplier supplier = supplierService.getSupplierById(expenseForm.getSupplierId());
        if (supplier == null) {
            throw new RuntimeException("供应商不存在");
        }
        
        expenseForm.setId(inMemoryStore.generateExpenseFormId());
        expenseForm.setFormNo(generateFormNo());
        expenseForm.setQuotedAmount(supplier.getQuotedPrice());
        expenseForm.setStatus(ExpenseForm.ExpenseFormStatus.DRAFT);
        expenseForm.setCreatedAt(LocalDateTime.now());
        expenseForm.setUpdatedAt(LocalDateTime.now());
        
        inMemoryStore.getExpenseForms().put(expenseForm.getId(), expenseForm);
        
        return expenseForm;
    }

    public ExpenseForm submitExpenseForm(Long expenseFormId) {
        ExpenseForm expenseForm = inMemoryStore.getExpenseForms().get(expenseFormId);
        if (expenseForm == null) {
            return null;
        }
        
        if (expenseForm.getStatus() != ExpenseForm.ExpenseFormStatus.DRAFT) {
            throw new RuntimeException("费用单状态不允许提交");
        }
        
        BigDecimal totalClaimed = expenseForm.getItems().stream()
                .map(ExpenseForm.ExpenseItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        expenseForm.setClaimedAmount(totalClaimed);
        
        Event event = eventService.getEventById(expenseForm.getEventId());
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        if (totalClaimed.compareTo(event.getTotalBudget()) > 0) {
            expenseForm.setStatus(ExpenseForm.ExpenseFormStatus.OVER_BUDGET);
            expenseForm.setReviewComment("费用申请超过活动预算，进入复核流程");
        } else {
            expenseForm.setStatus(ExpenseForm.ExpenseFormStatus.PENDING_REVIEW);
        }
        
        expenseForm.setSubmittedAt(LocalDateTime.now());
        expenseForm.setUpdatedAt(LocalDateTime.now());
        
        return expenseForm;
    }

    public ExpenseForm reviewExpenseForm(Long expenseFormId, boolean approved, String comment) {
        ExpenseForm expenseForm = inMemoryStore.getExpenseForms().get(expenseFormId);
        if (expenseForm == null) {
            return null;
        }
        
        if (expenseForm.getStatus() != ExpenseForm.ExpenseFormStatus.PENDING_REVIEW &&
            expenseForm.getStatus() != ExpenseForm.ExpenseFormStatus.OVER_BUDGET &&
            expenseForm.getStatus() != ExpenseForm.ExpenseFormStatus.REVIEWING) {
            throw new RuntimeException("费用单状态不允许审核");
        }
        
        expenseForm.setReviewComment(comment);
        expenseForm.setReviewedAt(LocalDateTime.now());
        expenseForm.setUpdatedAt(LocalDateTime.now());
        
        if (approved) {
            expenseForm.setStatus(ExpenseForm.ExpenseFormStatus.APPROVED);
            expenseForm.setApprovedAt(LocalDateTime.now());
            expenseForm.setApprovedAmount(expenseForm.getClaimedAmount());
        } else {
            expenseForm.setStatus(ExpenseForm.ExpenseFormStatus.REJECTED);
        }
        
        return expenseForm;
    }

    public ExpenseForm approveExpenseForm(Long expenseFormId) {
        return reviewExpenseForm(expenseFormId, true, "审核通过");
    }

    public ExpenseForm rejectExpenseForm(Long expenseFormId, String reason) {
        return reviewExpenseForm(expenseFormId, false, reason);
    }

    public ExpenseForm payExpenseForm(Long expenseFormId) {
        ExpenseForm expenseForm = inMemoryStore.getExpenseForms().get(expenseFormId);
        if (expenseForm == null) {
            return null;
        }
        
        if (expenseForm.getStatus() != ExpenseForm.ExpenseFormStatus.APPROVED) {
            throw new RuntimeException("费用单未审核通过，无法付款");
        }
        
        expenseForm.setStatus(ExpenseForm.ExpenseFormStatus.PAID);
        expenseForm.setUpdatedAt(LocalDateTime.now());
        
        return expenseForm;
    }

    public ExpenseForm updateExpenseForm(Long id, ExpenseForm updatedExpenseForm) {
        ExpenseForm existing = inMemoryStore.getExpenseForms().get(id);
        if (existing == null) {
            return null;
        }
        
        if (existing.getStatus() != ExpenseForm.ExpenseFormStatus.DRAFT) {
            throw new RuntimeException("费用单已提交，无法修改");
        }
        
        existing.setItems(updatedExpenseForm.getItems());
        existing.setRemark(updatedExpenseForm.getRemark());
        existing.setUpdatedAt(LocalDateTime.now());
        
        return existing;
    }

    public boolean isBudgetExceeded(Long eventId, BigDecimal claimedAmount) {
        Event event = eventService.getEventById(eventId);
        if (event == null) {
            return true;
        }
        return claimedAmount.compareTo(event.getTotalBudget()) > 0;
    }

    public BigDecimal calculateActualCateringCost(Long eventId) {
        int checkInCount = participantService.getCheckInCount(eventId);
        return materialService.calculateCateringCostByCheckIn(eventId, checkInCount);
    }

    private String generateFormNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        return "EF" + timestamp + String.format("%04d", (int) (Math.random() * 10000));
    }
}
