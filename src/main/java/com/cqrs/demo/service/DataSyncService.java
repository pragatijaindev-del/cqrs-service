package com.cqrs.demo.service;

import com.cqrs.demo.config.DBType;
import com.cqrs.demo.config.DataSourceContext;
import com.cqrs.demo.entity.Product;
import com.cqrs.demo.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DataSyncService {

    private final ProductRepository repository;

    private static final Logger log = LoggerFactory.getLogger(DataSyncService.class);

    private LocalDateTime lastSyncTime = LocalDateTime.now().minusMinutes(5);

    public DataSyncService(ProductRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedDelay = 15000)
   
    public void syncData() {

        log.info("Scheduler triggered");

        try {
            //  READ from WRITE DB
            DataSourceContext.set(DBType.WRITE);

            List<Product> products =
                    repository.findByUpdatedAtAfter(lastSyncTime);

            log.info("Fetched {} records from WRITE DB", products.size());

            if (products.isEmpty()) {
                return;
            }

            // WRITE into READ DB
            DataSourceContext.set(DBType.READ);

            List<Product> copyList = products.stream().map(p -> {
                Product copy = new Product();

               

                copy.setName(p.getName());
                copy.setDescription(p.getDescription());
                copy.setPrice(p.getPrice());
                copy.setQuantity(p.getQuantity());
                copy.setCreatedAt(p.getCreatedAt());
                copy.setUpdatedAt(p.getUpdatedAt());
                copy.setDeleted(p.isDeleted());

                return copy;
            }).toList();

            repository.saveAll(copyList);

            log.info("Data synced successfully");

            lastSyncTime = LocalDateTime.now();

        } catch (Exception ex) {
            log.error("Error occurred during data sync", ex);
        } finally {
            DataSourceContext.clear();
        }
    }
    }