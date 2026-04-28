package com.enterprise.event.controller;

import com.enterprise.event.service.ReportService;
import com.enterprise.event.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:3004")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {
        Map<String, Object> stats = reportService.getDashboardStatistics();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/events-budget")
    public ResponseEntity<List<Map<String, Object>>> getEventBudgetReport() {
        List<Map<String, Object>> report = reportService.getEventBudgetReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/suppliers-performance")
    public ResponseEntity<List<Map<String, Object>>> getSupplierPerformanceReport() {
        List<Map<String, Object>> report = reportService.getSupplierPerformanceReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/expenses")
    public ResponseEntity<List<Map<String, Object>>> getExpenseReport() {
        List<Map<String, Object>> report = reportService.getExpenseReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/attendance")
    public ResponseEntity<List<Map<String, Object>>> getAttendanceReport() {
        List<Map<String, Object>> report = reportService.getAttendanceReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/materials")
    public ResponseEntity<List<Map<String, Object>>> getMaterialReport() {
        List<Map<String, Object>> report = reportService.getMaterialReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/budget-summary")
    public ResponseEntity<Map<String, Object>> getBudgetSummaryReport() {
        Map<String, Object> summary = reportService.getBudgetSummaryReport();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/task-results")
    public ResponseEntity<List<ScheduledTaskService.TaskResult>> getTaskResults() {
        List<ScheduledTaskService.TaskResult> results = scheduledTaskService.getTaskResults();
        return ResponseEntity.ok(results);
    }

    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Object>> getAlerts() {
        Map<String, Object> alerts = new HashMap<>();
        
        alerts.put("lowCheckInEvents", scheduledTaskService.getEventsWithLowCheckInRate());
        alerts.put("pendingExpenseForms", scheduledTaskService.getPendingExpenseForms());
        alerts.put("overBudgetExpenseForms", scheduledTaskService.getOverBudgetExpenseForms());
        
        return ResponseEntity.ok(alerts);
    }

    @PostMapping("/run-tasks")
    public ResponseEntity<Map<String, Object>> runScheduledTasks() {
        scheduledTaskService.scanForUncheckedInEvents();
        scheduledTaskService.scanForUnsettledExpenseForms();
        scheduledTaskService.scanForOverBudgetEvents();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "定时任务已执行");
        
        return ResponseEntity.ok(result);
    }
}
