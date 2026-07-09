package fr.smartcampus.infrastructure.deployment;

import fr.smartcampus.shared.enums.DeploymentStatus;

import java.util.Map;

public interface DeploymentStrategy {

    DeploymentStatus deploy(String serviceName, String version, Map<String, Object> config);

    DeploymentStatus rollback(String deploymentId);

    boolean validate(String deploymentId);
}
