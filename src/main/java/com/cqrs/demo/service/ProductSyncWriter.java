package com.cqrs.demo.service;

import com.cqrs.demo.entity.Product;

import com.cqrs.demo.repository.read.ReadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
// This service is responsible for syncing data from WRITE DB to READ DB
public class ProductSyncWriter {

    private final ReadRepository readRepository;

    @Transactional(transactionManager = "readTransactionManager")// This method performs UPSERT operation to sync data into READ DB
    public void syncToReadDb(List<Product> products) {

        products.forEach(readRepository::upsert);// upsert each product into READ DB

        log.info("Upserted {} records into READ DB",
                products.size());// log the number of records synced
    }
}