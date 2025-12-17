package com.example.servicediscovery.health;

import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.EurekaClient;
import com.netflix.eureka.registry.PeerAwareInstanceRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class EurekaServerHealthIndicator implements HealthIndicator {

    private final EurekaClient eurekaClient;
    private final PeerAwareInstanceRegistry registry;

    @Autowired
    public EurekaServerHealthIndicator(EurekaClient eurekaClient, PeerAwareInstanceRegistry registry) {
        this.eurekaClient = eurekaClient;
        this.registry = registry;
    }

    @Override
    public Health health() {
        try {
            // Check Eureka server status
            if (eurekaClient.getInstanceRemoteStatus() != InstanceInfo.InstanceStatus.UP) {
                return Health.down()
                    .withDetail("error", "Eureka server is not available")
                    .build();
            }

            // Get registry statistics
            Map<String, Object> stats = getRegistryStats();
            
            return Health.up()
                .withDetails(stats)
                .build();
                
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }

    private Map<String, Object> getRegistryStats() {
        // Get number of registered applications
        int appCount = eurekaClient.getApplications().getRegisteredApplications().size();
        
        // Get total number of instances
        AtomicInteger instanceCount = new AtomicInteger();
        eurekaClient.getApplications().getRegisteredApplications()
            .forEach(app -> instanceCount.addAndGet(app.getInstances().size()));
        
        // Get basic registry information
        boolean isSelfPreservationEnabled = false;
        try {
            // Try to get self-preservation status (might not be available in all versions)
            isSelfPreservationEnabled = (boolean) registry.getClass()
                .getMethod("isSelfPreservationModeEnabled")
                .invoke(registry);
        } catch (Exception e) {
            // Method not available in this version
        }
        
        return Map.of(
            "registeredApplications", appCount,
            "registeredInstances", instanceCount.get(),
            "selfPreservationEnabled", isSelfPreservationEnabled,
            "timestamp", System.currentTimeMillis(),
            "status", "UP"
        );
    }
}
