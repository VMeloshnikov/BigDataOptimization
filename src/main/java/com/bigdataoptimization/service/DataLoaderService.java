package com.bigdataoptimization.service;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class DataLoaderService {
    private final JdbcTemplate jdbcTemplate;

    public DataLoaderService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Вставка 1 000 000 записей
    @Transactional
    public void generateOrders(int totalRecords) {
        String sql = "INSERT INTO orders (user_id, amount, created_at, status) VALUES (?, ?, ?, ?)";
        int batchSize = 5000;
        List<Object[]> batch = new ArrayList<>(batchSize);
        OffsetDateTime now = OffsetDateTime.now();

        for (int i = 0; i < totalRecords; i++) {
            batch.add(new Object[]{
                    ThreadLocalRandom.current().nextLong(1, 100_000),
                    BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(10, 5000)),
                    now.minusDays(ThreadLocalRandom.current().nextInt(0, 730)), // Разброс 2 года
                    "CREATED"
            });

            if (batch.size() == batchSize || i == totalRecords - 1) {
                jdbcTemplate.batchUpdate(sql, batch);
                System.out.println("Вставлено " + (i + 1) + " / " + totalRecords);
                batch.clear();
            }
        }
    }

    // 🔍 Проверка партицирования (Partition Pruning)
    @Transactional(readOnly = true)
    public void testPartitionPruning() {
        String sql = "EXPLAIN ANALYZE SELECT count(*) FROM orders WHERE created_at >= '2025-06-01' AND created_at < '2025-07-01'";
        System.out.println("\n PLAN партицирования (ищите Partition Pruning / Seq Scan на orders_2025):");
        jdbcTemplate.query(sql, (RowCallbackHandler) rs -> System.out.println(rs.getString(1)));
    }
}