package fr.smartcampus.infrastructure.cloud;

import fr.smartcampus.shared.enums.CloudProviderType;

import java.util.Map;

public interface CloudProvider {

    CloudProviderType getProviderType();

    Map<String, Object> deploy(String serviceName, Map<String, Object> config);

    Map<String, Object> scale(String serviceName, int replicas, Map<String, Object> config);

    Map<String, Object> monitor(String serviceName);

    Map<String, Object> backup(String serviceName, String strategy);

    Map<String, Object> restore(String serviceName, String backupId);
}
