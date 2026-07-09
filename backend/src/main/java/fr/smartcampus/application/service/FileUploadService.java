package fr.smartcampus.application.service;

import fr.smartcampus.shared.dto.response.FileUploadResponse;
import fr.smartcampus.shared.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class FileUploadService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/gif",
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    public FileUploadResponse uploadFile(MultipartFile file, String directory) {
        validateFile(file);

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getFileExtension(originalFilename);
        String storedName = UUID.randomUUID() + fileExtension;

        Path targetDir = Paths.get(uploadDir, directory);
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            throw new BadRequestException("Impossible de créer le répertoire de destination: " + e.getMessage());
        }

        Path targetPath = targetDir.resolve(storedName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Erreur lors de l'enregistrement du fichier: " + e.getMessage());
        }

        String fileUrl = "/files/" + directory + "/" + storedName;

        return FileUploadResponse.builder()
                .fileName(originalFilename)
                .fileUrl(fileUrl)
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .build();
    }

    public void deleteFile(String filePath) {
        Path fullPath = Paths.get(uploadDir, filePath);
        try {
            if (Files.exists(fullPath)) {
                Files.delete(fullPath);
            }
        } catch (IOException e) {
            log.warn("Erreur lors de la suppression du fichier: {}", e.getMessage());
        }
    }

    public Path getFilePath(String directory, String fileName) {
        Path filePath = Paths.get(uploadDir, directory, fileName);
        if (!Files.exists(filePath)) {
            throw new BadRequestException("Fichier non trouvé: " + fileName);
        }
        return filePath;
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier ne peut pas être vide");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("La taille du fichier ne doit pas dépasser 10 Mo");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Type de fichier non autorisé: " + contentType
                    + ". Types autorisés: images (JPEG, PNG, GIF), PDF, documents Word et Excel");
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex >= 0) {
            return filename.substring(lastDotIndex);
        }
        return "";
    }
}
