package com.enterprise.event.controller;

import com.enterprise.event.entity.ExpenseForm;
import com.enterprise.event.service.ExpenseFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expense-forms")
@CrossOrigin(origins = "http://localhost:3004")
public class ExpenseFormController {

    @Autowired
    private ExpenseFormService expenseFormService;

    @GetMapping
    public List<ExpenseForm> getAllExpenseForms() {
        return expenseFormService.getAllExpenseForms();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseForm> getExpenseFormById(@PathVariable Long id) {
        ExpenseForm expenseForm = expenseFormService.getExpenseFormById(id);
        if (expenseForm == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(expenseForm);
    }

    @GetMapping("/event/{eventId}")
    public List<ExpenseForm> getExpenseFormsByEventId(@PathVariable Long eventId) {
        return expenseFormService.getExpenseFormsByEventId(eventId);
    }

    @GetMapping("/supplier/{supplierId}")
    public List<ExpenseForm> getExpenseFormsBySupplierId(@PathVariable Long supplierId) {
        return expenseFormService.getExpenseFormsBySupplierId(supplierId);
    }

    @GetMapping("/status/{status}")
    public List<ExpenseForm> getExpenseFormsByStatus(@PathVariable ExpenseForm.ExpenseFormStatus status) {
        return expenseFormService.getExpenseFormsByStatus(status);
    }

    @GetMapping("/over-budget")
    public List<ExpenseForm> getOverBudgetExpenseForms() {
        return expenseFormService.getOverBudgetExpenseForms();
    }

    @PostMapping
    public ResponseEntity<ExpenseForm> createExpenseForm(@RequestBody ExpenseForm expenseForm) {
        try {
            ExpenseForm created = expenseFormService.createExpenseForm(expenseForm);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ExpenseForm> submitExpenseForm(@PathVariable Long id) {
        try {
            ExpenseForm submitted = expenseFormService.submitExpenseForm(id);
            if (submitted == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(submitted);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ExpenseForm> approveExpenseForm(@PathVariable Long id) {
        try {
            ExpenseForm approved = expenseFormService.approveExpenseForm(id);
            if (approved == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(approved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ExpenseForm> rejectExpenseForm(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        try {
            String reason = body != null ? body.getOrDefault("reason", "审核不通过") : "审核不通过";
            ExpenseForm rejected = expenseFormService.rejectExpenseForm(id, reason);
            if (rejected == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(rejected);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<ExpenseForm> payExpenseForm(@PathVariable Long id) {
        try {
            ExpenseForm paid = expenseFormService.payExpenseForm(id);
            if (paid == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(paid);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseForm> updateExpenseForm(@PathVariable Long id, @RequestBody ExpenseForm expenseForm) {
        try {
            ExpenseForm updated = expenseFormService.updateExpenseForm(id, expenseForm);
            if (updated == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/check-budget/{eventId}")
    public ResponseEntity<Map<String, Object>> checkBudget(@PathVariable Long eventId, @RequestParam BigDecimal amount) {
        boolean isOverBudget = expenseFormService.isBudgetExceeded(eventId, amount);
        Map<String, Object> result = new HashMap<>();
        result.put("isOverBudget", isOverBudget);
        result.put("claimedAmount", amount);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/event/{eventId}/actual-catering-cost")
    public ResponseEntity<Map<String, BigDecimal>> getActualCateringCost(@PathVariable Long eventId) {
        BigDecimal cost = expenseFormService.calculateActualCateringCost(eventId);
        Map<String, BigDecimal> result = new HashMap<>();
        result.put("actualCateringCost", cost);
        return ResponseEntity.ok(result);
    }
}
