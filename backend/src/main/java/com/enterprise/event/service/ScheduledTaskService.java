package com.enterprise.event.service;

import com.enterprise.event.entity.Event;
import com.enterprise.event.entity.ExpenseForm;
import com.enterprise.event.entity.Participant;
import com.enterprise.event.store.InMemoryStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduledTaskService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private InMemoryStore inMemoryStore;

    @Autowired
    private EventService eventService;

    @Autowired
    private ParticipantService participantService;

    @Autowired
    private ExpenseFormService expenseFormService;

    private final List<TaskResult> taskResults = new ArrayList<>();

    public static class TaskResult {
        private String taskName;
        private LocalDateTime executeTime;
        private String result;
        private int affectedCount;

        public TaskResult(String taskName, LocalDateTime executeTime, String result, int affectedCount) {
            this.taskName = taskName;
            this.executeTime = executeTime;
            this.result = result;
            this.affectedCount = affectedCount;
        }

        public String getTaskName() { return taskName; }
        public LocalDateTime getExecuteTime() { return executeTime; }
        public String getResult() { return result; }
        public int getAffectedCount() { return affectedCount; }
    }

    @Scheduled(fixedRate = 60000)
    public void scanForUncheckedInEvents() {
        logger.info("执行定时任务：扫描未签到活动");
        
        List<Event> ongoingEvents = eventService.getOngoingEvents();
        int unregisteredCount = 0;
        
        for (Event event : ongoingEvents) {
            int registeredCount = participantService.getRegisteredCount(event.getId());
            int checkInCount = participantService.getCheckInCount(event.getId());
            
            if (registeredCount > 0 && checkInCount == 0) {
                logger.warn("活动 [{}] 已开始但无人员签到", event.getTheme());
                unregisteredCount++;
            }
        }
        
        TaskResult result = new TaskResult(
            "扫描未签到活动",
            LocalDateTime.now(),
            "扫描完成",
            unregisteredCount
        );
        addTaskResult(result);
        
        logger.info("扫描未签到活动完成，发现 {} 个异常活动", unregisteredCount);
    }

    @Scheduled(fixedRate = 120000)
    public void scanForUnsettledExpenseForms() {
        logger.info("执行定时任务：扫描未核销费用单");
        
        List<Event> completedEvents = eventService.getCompletedEvents();
        int unsettledCount = 0;
        
        for (Event event : completedEvents) {
            List<ExpenseForm> expenseForms = expenseFormService.getExpenseFormsByEventId(event.getId());
            
            long pendingCount = expenseForms.stream()
                    .filter(ef -> ef.getStatus() == ExpenseForm.ExpenseFormStatus.DRAFT ||
                            ef.getStatus() == ExpenseForm.ExpenseFormStatus.PENDING_REVIEW ||
                            ef.getStatus() == ExpenseForm.ExpenseFormStatus.OVER_BUDGET ||
                            ef.getStatus() == ExpenseForm.ExpenseFormStatus.REVIEWING)
                    .count();
            
            if (pendingCount > 0) {
                logger.warn("活动 [{}] 存在 {} 个未核销费用单", event.getTheme(), pendingCount);
                unsettledCount += pendingCount;
            }
        }
        
        TaskResult result = new TaskResult(
            "扫描未核销费用单",
            LocalDateTime.now(),
            "扫描完成",
            unsettledCount
        );
        addTaskResult(result);
        
        logger.info("扫描未核销费用单完成，发现 {} 个未核销费用单", unsettledCount);
    }

    @Scheduled(fixedRate = 180000)
    public void scanForOverBudgetEvents() {
        logger.info("执行定时任务：扫描超预算活动");
        
        List<Event> allEvents = eventService.getAllEvents();
        int overBudgetCount = 0;
        
        for (Event event : allEvents) {
            if (event.getOccupiedBudget() != null && event.getTotalBudget() != null) {
                if (event.getOccupiedBudget().compareTo(event.getTotalBudget()) > 0) {
                    logger.warn("活动 [{}] 超预算：已占用 {}，总预算 {}", 
                        event.getTheme(), event.getOccupiedBudget(), event.getTotalBudget());
                    overBudgetCount++;
                }
            }
        }
        
        TaskResult result = new TaskResult(
            "扫描超预算活动",
            LocalDateTime.now(),
            "扫描完成",
            overBudgetCount
        );
        addTaskResult(result);
        
        logger.info("扫描超预算活动完成，发现 {} 个超预算活动", overBudgetCount);
    }

    public List<TaskResult> getTaskResults() {
        return new ArrayList<>(taskResults);
    }

    private void addTaskResult(TaskResult result) {
        taskResults.add(result);
        if (taskResults.size() > 100) {
            taskResults.remove(0);
        }
    }

    public List<Event> getEventsWithLowCheckInRate() {
        List<Event> ongoingEvents = eventService.getOngoingEvents();
        return ongoingEvents.stream()
                .filter(event -> {
                    int registeredCount = participantService.getRegisteredCount(event.getId());
                    int checkInCount = participantService.getCheckInCount(event.getId());
                    if (registeredCount == 0) return false;
                    double rate = (double) checkInCount / registeredCount;
                    return rate < 0.5;
                })
                .collect(Collectors.toList());
    }

    public List<ExpenseForm> getPendingExpenseForms() {
        return expenseFormService.getExpenseFormsByStatus(ExpenseForm.ExpenseFormStatus.PENDING_REVIEW);
    }

    public List<ExpenseForm> getOverBudgetExpenseForms() {
        return expenseFormService.getOverBudgetExpenseForms();
    }
}
