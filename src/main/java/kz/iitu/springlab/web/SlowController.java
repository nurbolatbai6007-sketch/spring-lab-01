package kz.iitu.springlab.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Lab 13 Task 4: an endpoint that does nothing but wait.
// It isolates the effect of threads from everything else (no database, no logic).
@RestController
public class SlowController {

    @GetMapping("/api/slow")
    public Map<String, Object> slow() throws InterruptedException {
        Thread.sleep(300); // the delay
        return Map.of("ok", true,
                "thread", Thread.currentThread().toString());
    }
}