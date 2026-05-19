package com.bigdataoptimization.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    public DataSource routingDataSource(Environment env) {
        // 🔹 PRIMARY DataSource (явная инициализация Hikari)
        HikariDataSource primaryDs = new HikariDataSource();
        primaryDs.setJdbcUrl(env.getProperty("spring.datasource.url"));
        primaryDs.setUsername(env.getProperty("spring.datasource.username"));
        primaryDs.setPassword(env.getProperty("spring.datasource.password"));
        primaryDs.setMaximumPoolSize(env.getProperty("spring.datasource.hikari.maximum-pool-size", Integer.class, 20));
        primaryDs.setConnectionTimeout(env.getProperty("spring.datasource.hikari.connection-timeout", Long.class, 20000L));

        // 🔹 REPLICA DataSource
        HikariDataSource replicaDs = new HikariDataSource();
        replicaDs.setJdbcUrl(env.getProperty("replica.datasource.url"));
        replicaDs.setUsername(env.getProperty("replica.datasource.username"));
        replicaDs.setPassword(env.getProperty("replica.datasource.password"));
        replicaDs.setMaximumPoolSize(env.getProperty("replica.datasource.hikari.maximum-pool-size", Integer.class, 10));
        replicaDs.setReadOnly(true);

        // 🔹 ROUTER (выбирает пул в зависимости от @Transactional)
        AbstractRoutingDataSource router = new AbstractRoutingDataSource() {
            @Override
            protected Object determineCurrentLookupKey() {
                // Если транзакция только для чтения -> replica, иначе -> primary
                return TransactionSynchronizationManager.isCurrentTransactionReadOnly() ? "replica" : "primary";
            }
        };

        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put("primary", primaryDs);
        targetDataSources.put("replica", replicaDs);

        router.setTargetDataSources(targetDataSources);
        router.setDefaultTargetDataSource(primaryDs);
        router.afterPropertiesSet(); // Обязательно для инициализации роутера

        return router;
    }

    @Bean
    @Primary
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}