package fr.smartcampus.application.service;

import fr.smartcampus.infrastructure.datawarehouse.DataWarehouseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ETLService {

    private final DataWarehouseService dataWarehouseService;

    private final List<Map<String, Object>> jobHistory = new ArrayList<>();

    public Map<String, Object> extractFromSource(String sourceType, String sourceConfig) {
        log.info("Extracting data from source: type={}, config={}", sourceType, sourceConfig);
        Map<String, Object> result = new HashMap<>();
        result.put("sourceType", sourceType);
        result.put("sourceConfig", sourceConfig);
        result.put("extractedAt", LocalDateTime.now());
        result.put("recordsExtracted", 0);
        result.put("status", "SUCCESS");
        return result;
    }

    public Map<String, Object> transformData(String transformationType, Map<String, Object> inputData) {
        log.info("Transforming data: type={}", transformationType);
        Map<String, Object> result = new HashMap<>();
        result.put("transformationType", transformationType);
        result.put("transformedAt", LocalDateTime.now());
        result.put("inputRecords", inputData != null ? inputData.size() : 0);
        result.put("status", "SUCCESS");
        return result;
    }

    public Map<String, Object> loadToTarget(String targetType, String targetTable, Map<String, Object> data) {
        log.info("Loading data to target: type={}, table={}", targetType, targetTable);
        Map<String, Object> result = new HashMap<>();
        result.put("targetType", targetType);
        result.put("targetTable", targetTable);
        result.put("loadedAt", LocalDateTime.now());
        result.put("recordsLoaded", 0);
        result.put("status", "SUCCESS");
        return result;
    }

    public Map<String, Object> executeETLJob(String jobName, String sourceTable, String targetTable) {
        log.info("Executing ETL job '{}' : {} -> {}", jobName, sourceTable, targetTable);
        Map<String, Object> jobResult = dataWarehouseService.runETLPipeline(jobName, sourceTable, targetTable);
        jobHistory.add(jobResult);
        return jobResult;
    }

    public Map<String, Object> scheduleETLJob(String jobName, String cronExpression, String sourceTable, String targetTable) {
        log.info("Scheduling ETL job '{}' with cron '{}' : {} -> {}", jobName, cronExpression, sourceTable, targetTable);
        Map<String, Object> schedule = new HashMap<>();
        schedule.put("jobName", jobName);
        schedule.put("cronExpression", cronExpression);
        schedule.put("sourceTable", sourceTable);
        schedule.put("targetTable", targetTable);
        schedule.put("scheduledAt", LocalDateTime.now());
        schedule.put("status", "SCHEDULED");
        return schedule;
    }

    public List<Map<String, Object>> getJobHistory() {
        return new ArrayList<>(jobHistory);
    }

    public Map<String, Object> getJobStatus(String jobName) {
        Optional<Map<String, Object>> lastJob = jobHistory.stream()
                .filter(job -> jobName.equals(job.get("pipeline")))
                .reduce((first, second) -> second);

        Map<String, Object> status = new HashMap<>();
        status.put("jobName", jobName);
        if (lastJob.isPresent()) {
            status.put("lastRun", lastJob.get().get("completedAt"));
            status.put("lastStatus", lastJob.get().get("status"));
        } else {
            status.put("lastRun", null);
            status.put("lastStatus", "NEVER_RUN");
        }
        return status;
    }

    public Map<String, Object> getETLStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalJobsExecuted", jobHistory.size());
        long successful = jobHistory.stream()
                .filter(j -> "SUCCESS".equals(j.get("status")))
                .count();
        stats.put("successfulJobs", successful);
        stats.put("failedJobs", jobHistory.size() - successful);
        stats.put("lastExecution", jobHistory.isEmpty() ? null :
                jobHistory.get(jobHistory.size() - 1).get("completedAt"));
        return stats;
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void scheduledDailyETL() {
        log.info("Running scheduled daily ETL jobs");
        executeETLJob("daily-student-sync", "students", "dw_students");
    }
}
