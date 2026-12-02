package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
public class SlowReactiveController {

    // 1) Correct: Mono.delay - no thread waits during the 300 ms
    @GetMapping("/slow")
    public Mono<Map<String, Object>> slow() {
        return Mono.delay(Duration.ofMillis(300))
                .map(t -> Map.of("ok", true,
                        "thread", Thread.currentThread().getName()));
    }

    // 2) The mistake: Thread.sleep blocks the event loop thread for 300 ms
    @GetMapping("/blocking")
    public Mono<Map<String, Object>> blocking() throws InterruptedException {
        Thread.sleep(300);
        return Mono.just(Map.of("ok", true,
                "thread", Thread.currentThread().getName()));
    }

    // 3) The fix: the same sleep, moved off the event loop to boundedElastic
    @GetMapping("/blocking-fixed")
    public Mono<Map<String, Object>> blockingFixed() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(300);
                    return Map.<String, Object>of("ok", true,
                            "thread", Thread.currentThread().getName());
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}