package kz.iitu.springlab.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class CatalogueReportJob {

    private static final Logger log = LoggerFactory.getLogger(CatalogueReportJob.class);

    private final BookRepository books;

    public CatalogueReportJob(BookRepository books) {
        this.books = books;
    }

    // Lab 13 Task 3: a scheduled report.
    // It touches the database, so we use fixedDelay: the next run starts 30 s
    // AFTER the previous one has finished, so two runs never overlap.
    @Scheduled(fixedDelay = 30, timeUnit = TimeUnit.SECONDS)
    void reportCatalogueSize() {
        long n = books.count();
        log.info("{} books in the catalogue (thread {})", n, Thread.currentThread().getName());
    }
}