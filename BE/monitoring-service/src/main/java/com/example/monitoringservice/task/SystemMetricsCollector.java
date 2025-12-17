package com.example.monitoringservice.task;

import com.example.monitoringservice.service.MonitoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Paths;

@Slf4j
@Component
@RequiredArgsConstructor
public class SystemMetricsCollector {

    private final MonitoringService monitoringService;
    private final OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
    private static final String SERVICE_NAME = "monitoring-service";

    @Scheduled(fixedRate = 60000) // Every minute
    public void collectSystemMetrics() {
        try {
            // Get CPU usage
            double cpuLoad = osBean.getSystemLoadAverage();
            if (cpuLoad < 0) {
                cpuLoad = 0; // Negative values indicate it's not available
            }

            // Get memory usage
            Runtime runtime = Runtime.getRuntime();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            double memoryUsage = ((double) (totalMemory - freeMemory) / totalMemory) * 100;

            // Get disk usage
            FileStore store = Files.getFileStore(Paths.get(".").toAbsolutePath().getRoot());
            long totalSpace = store.getTotalSpace();
            long usableSpace = store.getUsableSpace();
            double diskUsage = ((double) (totalSpace - usableSpace) / totalSpace) * 100;

            // Record metrics
            monitoringService.recordSystemMetrics(cpuLoad, memoryUsage, diskUsage, SERVICE_NAME);

        } catch (Exception e) {
            log.error("Error collecting system metrics", e);
            monitoringService.recordError(
                    "SystemMetricsError",
                    "Failed to collect system metrics: " + e.getMessage(),
                    null,
                    SERVICE_NAME
            );
        }
    }
}