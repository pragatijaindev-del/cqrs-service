package com.cqrs.demo.service;

import com.cqrs.demo.entity.Product;

import com.cqrs.demo.repository.write.WriteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
// This service runs every 15 seconds to sync data from WRITE DB to READ DB
public class DataSyncService {

    private final WriteRepository writeRepository;
    private final ProductSyncWriter productSyncWriter;

    private LocalDateTime lastSyncTime =
            LocalDateTime.now().minusMinutes(5);// fetch records updated in last 5 minutes on first run

    @Scheduled(fixedDelay = 15000)
    public void syncData() {

        log.info("Scheduler triggered");

        try {

            List<Product> products =
                    writeRepository.findByUpdatedAtAfter(lastSyncTime);

            log.info("Fetched {} records from WRITE DB",
                    products.size());

            if (products.isEmpty()) {
                return;
            }

            productSyncWriter.syncToReadDb(products);

            log.info("Data synced successfully");
//Incremental sync - update lastSyncTime to the latest updatedAt from fetched records
            lastSyncTime = products.stream()// fetch product list
                    .map(Product::getUpdatedAt)// get latest update time
                    .max(LocalDateTime::compareTo)// get max update time
                    .orElse(lastSyncTime);// if no records, keep last sync time unchanged

        } catch (Exception ex) {// catch any exception to prevent scheduler from crashing

            log.error("Error occurred during sync", ex);//
        }
    }
}