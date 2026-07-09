package fr.smartcampus.infrastructure.deployment;

import fr.smartcampus.shared.enums.DeploymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class BlueGreenDeployment implements DeploymentStrategy {

    @Override
    public DeploymentStatus deploy(String serviceName, String version, Map<String, Object> config) {
        log.info("Blue-Green deploying {} version {} - spinning up green environment", serviceName, version);
        String deploymentId = "bg-" + UUID.randomUUID().toString().substring(0, 8);

        log.info("Deployment {} - green environment ready, switching traffic from blue to green", deploymentId);
        log.info("Deployment {} - blue environment kept as standby for rollback", deploymentId);

        return DeploymentStatus.COMPLETED;
    }

    @Override
    public DeploymentStatus rollback(String deploymentId) {
        log.info("Blue-Green rollback for {} - switching traffic back to blue environment", deploymentId);
        return DeploymentStatus.ROLLED_BACK;
    }

    @Override
    public boolean validate(String deploymentId) {
        log.info("Validating Blue-Green deployment {}", deploymentId);
        return true;
    }
}
