package kz.iitu.springlab.notify;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Service
public class LoanNotificationService {

    private static final Logger log = LoggerFactory.getLogger(LoanNotificationService.class);

    // Lab 13 Task 2: slow work (stands in for a mail server).
    // We pass the loan id, not the entity: the async method runs outside the caller's transaction.
    @Async
    public CompletableFuture<Void> loanConfirmed(long loanId) {
        log.info("sending confirmation for {} on {}", loanId, Thread.currentThread().getName());
        sleep(Duration.ofSeconds(2));
        log.info("confirmation for {} sent on {}", loanId, Thread.currentThread().getName());
        return CompletableFuture.completedFuture(null);
    }
    // Lab 13 Task 2: broken on purpose - self-invocation.
    // This method calls loanConfirmed() from the SAME class (this.loanConfirmed),
    // so the call does not go through the Spring proxy and @Async is ignored.
    public void confirmViaSelf(long loanId) {
        log.info("confirmViaSelf for {} on {}", loanId, Thread.currentThread().getName());
        this.loanConfirmed(loanId);
    }

    private void sleep(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}