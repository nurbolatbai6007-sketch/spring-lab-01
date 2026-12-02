package kz.iitu.springlab.web;

import kz.iitu.springlab.notify.LoanNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private static final Logger log = LoggerFactory.getLogger(LoanController.class);

    private final LoanNotificationService notifications;

    public LoanController(LoanNotificationService notifications) {
        this.notifications = notifications;
    }

    // The endpoint that triggers the slow task
    @PostMapping("/{id}/confirm")
    public Map<String, Object> confirm(@PathVariable long id) {
        log.info("request to confirm loan {} on {}", id, Thread.currentThread().getName());
        notifications.loanConfirmed(id);
        return Map.of("loanId", id, "status", "confirmation started");
    }
    // Lab 13 Task 2: self-invocation demo (the async method is called from inside the service)
    @PostMapping("/{id}/confirm-self")
    public Map<String, Object> confirmSelf(@PathVariable long id) {
        log.info("request to confirm (self-invocation) loan {} on {}", id, Thread.currentThread().getName());
        notifications.confirmViaSelf(id);
        return Map.of("loanId", id, "status", "self-invocation");
    }
}