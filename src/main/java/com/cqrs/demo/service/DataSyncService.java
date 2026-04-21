package com.cqrs.demo.service;

import com.cqrs.demo.config.*;
import com.cqrs.demo.entity.Product;
import com.cqrs.demo.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DataSyncService {

    @Autowired
    private ProductRepository repository;

    private static final Logger log = LoggerFactory.getLogger(DataSyncService.class);

       private LocalDateTime lastSyncTime = LocalDateTime.now().minusMinutes(5);

    @Scheduled(fixedDelay = 15000)
    public void syncData() {

        log.info("Scheduler triggered");

        try {
            // Step 1 → READ from WRITE DB
            DataSourceContext.set(DBType.WRITE);
            log.info("Reading data from WRITE DB after: {}", lastSyncTime);

            List<Product> products =
                    repository.findByUpdatedAtAfter(lastSyncTime);

            log.info("Fetched {} records from WRITE DB", products.size());

            
            if (products.isEmpty()) {
                log.info("No new data to sync");
                return;
            }

            // Step 2 → WRITE into READ DB
            DataSourceContext.set(DBType.READ);
            log.info("Writing {} records into READ DB", products.size());

            repository.saveAll(products);

            log.info("Data successfully synced to READ DB");

            // Step 3 → update sync time
            lastSyncTime = LocalDateTime.now();
            log.info("Updated lastSyncTime to {}", lastSyncTime);

        } catch (Exception ex) {
            log.error("Error occurred during data sync", ex.getMessage());
        } finally {
            DataSourceContext.clear();
            log.info("DataSourceContext cleared after sync");
        }
    }
}