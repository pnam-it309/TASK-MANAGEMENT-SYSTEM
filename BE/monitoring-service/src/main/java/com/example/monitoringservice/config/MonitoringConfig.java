package com.example.monitoringservice.config;

import io.micrometer.core.instrument.binder.MeterBinder;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.binder.db.DatabaseTableMetrics;

import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.sql.DataSource;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class MonitoringConfig {

    private final DataSource dataSource;

    @Bean
    public DatabaseTableMetrics databaseTableMetrics() {
        return new DatabaseTableMetrics(
            dataSource,
            "monitoring",
            "monitoring_metrics",
            Collections.singletonList(Tag.of("description", "Metrics collected from the monitoring service"))
        );
    }
}
