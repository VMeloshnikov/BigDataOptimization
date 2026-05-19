package com.bigdataoptimization.runner;

import com.bigdataoptimization.service.DataLoaderService;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DataRunner implements CommandLineRunner {
    private final DataLoaderService dataLoaderService;

    @Override
    public void run(String... args) {
        System.out.println("Генерация 1 000 000 заказов...");
        dataLoaderService.generateOrders(1_000_000);

        System.out.println("\n Проверка партицирования:");
        dataLoaderService.testPartitionPruning();
    }
}
