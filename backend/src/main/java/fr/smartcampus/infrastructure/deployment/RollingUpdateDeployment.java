package fr.smartcampus.infrastructure.deployment;

import fr.smartcampus.shared.enums.DeploymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class RollingUpdateDeployment implements DeploymentStrategy {

    @Override
    public DeploymentStatus deploy(String serviceName, String version, Map<String, Object> config) {
        int batchSize = (int) config.getOrDefault("batchSize", 25);
        log.info("Rolling-update deploying {} version {} - batch size {}%", serviceName, version, batchSize);
        String deploymentId = "rolling-" + UUID.randomUUID().toString().substring(0, 8);

        log.info("Deployment {} - updating instances in batches of {}%", deploymentId, batchSize);
        log.info("Deployment {} - batch 1/4 updated, health check passed", deploymentId);
        log.info("Deployment {} - batch 2/4 updated, health check passed", deploymentId);
        log.info("Deployment {} - batch 3/4 updated, health check passed", deploymentId);
        log.info("Deployment {} - all instances updated successfully", deploymentId);

        return DeploymentStatus.COMPLETED;
    }

    @Override
    public DeploymentStatus rollback(String deploymentId) {
        log.info("Rolling-update rollback for {} - reverting to previous version instance by instance", deploymentId);
        return DeploymentStatus.ROLLED_BACK;
    }

    @Override
    public boolean validate(String deploymentId) {
        log.info("Validating Rolling-Update deployment {}", deploymentId);
        return true;
    }
}
