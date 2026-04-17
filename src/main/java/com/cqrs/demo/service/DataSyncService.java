package com.cqrs.demo.service;

import com.cqrs.demo.config.*;
import com.cqrs.demo.entity.Product;
import com.cqrs.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;



@Service
public class DataSyncService {

    @Autowired
    private ProductRepository repository;

    private LocalDateTime lastSyncTime = LocalDateTime.now().minusMinutes(5);

    @Scheduled(fixedDelay = 15000)
    public void syncData() {

        try {
            // Step 1 → READ from WRITE DB
            DataSourceContext.set(DBType.WRITE);
            List<Product> products =
                    repository.findByUpdatedAtAfter(lastSyncTime);

            // Step 2 → WRITE into READ DB
            DataSourceContext.set(DBType.READ);
            repository.saveAll(products);

            // Step 3 → update last sync time
            lastSyncTime = LocalDateTime.now();

        } finally {
            DataSourceContext.clear(); // cleanup
        }
    }
}


