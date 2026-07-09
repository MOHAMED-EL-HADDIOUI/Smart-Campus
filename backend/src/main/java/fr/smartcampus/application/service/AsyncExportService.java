package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ExportJob;
import fr.smartcampus.infrastructure.persistence.repository.ExportJobRepository;
import fr.smartcampus.shared.export.CsvExporter;
import fr.smartcampus.shared.export.ExcelExporter;
import fr.smartcampus.shared.export.PdfTableBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Asynchronous export service with job queue support and progress tracking.
 * Exports are executed via Spring @Async to avoid blocking request threads.
 * Clients poll GET /v1/export/jobs/{jobId} for progress and download when ready.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncExportService {

    private final ExportJobRepository exportJobRepository;

    /**
     * Submits an export job for async processing.
     * Returns the job ID immediately so the client can poll for status.
     */
    @Transactional
    public String submitExportJob(Long userId, ExportJob.ExportFormat format,
                                   String resourceType, List<?> data,
                                   String[] headers, String title) {
        ExportJob job = ExportJob.builder()
                .jobId(UUID.randomUUID().toString())
                .userId(userId)
                .format(format)
                .resourceType(resourceType)
                .status(ExportJob.ExportStatus.PENDING)
                .totalRows(data.size())
                .processedRows(0)
                .build();
        exportJobRepository.save(job);
        log.info("Export job {} created: {} {} ({} rows)", job.getJobId(), format, resourceType, data.size());
        return job.getJobId();
    }

    /**
     * Processes an export job asynchronously.
     * This method is called by the async executor after submitExportJob.
     */
    @Async
    public void processExportJob(String jobId, List<?> data, String[] headers, String title) {
        ExportJob job = exportJobRepository.findByJobId(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Export job not found: " + jobId));

        try {
            job.markRunning();
            exportJobRepository.save(job);

            byte[] result;
            String filename;
            String suffix = job.getResourceType().toLowerCase().replaceAll("\\s+", "_");

            switch (job.getFormat()) {
                case PDF -> {
                    result = PdfTableBuilder.build(title, headers, data);
                    filename = suffix + ".pdf";
                }
                case EXCEL -> {
                    result = ExcelExporter.build(title, headers, data);
                    filename = suffix + ".xlsx";
                }
                case CSV -> {
                    result = CsvExporter.build(headers, data);
                    filename = suffix + ".csv";
                }
                default -> throw new IllegalArgumentException("Unsupported format: " + job.getFormat());
            }

            job.markCompleted(result, filename);
            exportJobRepository.save(job);
            log.info("Export job {} completed: {} bytes", jobId, result.length);
        } catch (IOException e) {
            log.error("Export job {} failed", jobId, e);
            job.markFailed(e.getMessage());
            exportJobRepository.save(job);
        } catch (Exception e) {
            log.error("Export job {} failed unexpectedly", jobId, e);
            job.markFailed("Internal error: " + e.getMessage());
            exportJobRepository.save(job);
        }
    }

    /**
     * Gets the current status and result of an export job.
     */
    @Transactional(readOnly = true)
    public ExportJob getJobStatus(String jobId) {
        return exportJobRepository.findByJobId(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Export job not found: " + jobId));
    }

    /**
     * Gets all export jobs for a user, ordered by creation time (newest first).
     */
    @Transactional(readOnly = true)
    public List<ExportJob> getUserJobs(Long userId) {
        return exportJobRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Cleans up completed jobs older than the specified number of days.
     */
    @Transactional
    public void cleanupOldJobs(int olderThanDays) {
        List<ExportJob> oldJobs = exportJobRepository.findAll().stream()
                .filter(j -> j.getStatus() == ExportJob.ExportStatus.COMPLETED
                        || j.getStatus() == ExportJob.ExportStatus.FAILED)
                .filter(j -> j.getCompletedAt() != null
                        && j.getCompletedAt().isBefore(java.time.LocalDateTime.now().minusDays(olderThanDays)))
                .toList();
        oldJobs.forEach(ExportJob::softDelete);
        exportJobRepository.saveAll(oldJobs);
        log.info("Cleaned up {} old export jobs", oldJobs.size());
    }
}
