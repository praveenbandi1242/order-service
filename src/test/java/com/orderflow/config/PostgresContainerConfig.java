package com.orderflow.config;

import org.testcontainers.containers.PostgreSQLContainer;

public class PostgresContainerConfig {

    private static final PostgreSQLContainer<?> POSTGRES_CONTAINER =
            new PostgreSQLContainer<>("postgres:17")
                    .withDatabaseName("order_db")
                    .withUsername("postgres")
                    .withPassword("postgres");

    static {
        POSTGRES_CONTAINER.start();
    }

    public static PostgreSQLContainer<?> getContainer() {
        return POSTGRES_CONTAINER;
    }
}