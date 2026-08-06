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

    private static final String DIRECTORY_PATTERN = "[a-zA-Z0-9_-]+";

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    public FileUploadResponse uploadFile(MultipartFile file, String directory) {
        validateFile(file);

        // SECURITY: the directory segment must be a simple name. Rejecting
        // separators and ".." prevents path traversal on the write path.
        String safeDirectory = directory == null || directory.isBlank() ? "general" : directory;
        if (!safeDirectory.matches(DIRECTORY_PATTERN)) {
            throw new BadRequestException("Nom de répertoire invalide: " + safeDirectory);
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getFileExtension(originalFilename);
        String storedName = UUID.randomUUID() + fileExtension;

        Path uploadBase = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path targetDir = uploadBase.resolve(safeDirectory).normalize();
        if (!targetDir.startsWith(uploadBase)) {
            throw new BadRequestException("Path traversal detected in upload directory");
        }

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

        String fileUrl = "/files/" + safeDirectory + "/" + storedName;

        return FileUploadResponse.builder()
                .fileName(originalFilename)
                .fileUrl(fileUrl)
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .build();
    }

    public void deleteFile(String filePath) {
        Path fullPath = Paths.get(uploadDir, filePath).normalize();
        // Prevent path traversal - verify the resolved path stays within upload directory
        Path uploadBase = Paths.get(uploadDir).normalize();
        if (!fullPath.startsWith(uploadBase)) {
            throw new BadRequestException("Path traversal detected in file deletion");
        }
        try {
            if (Files.exists(fullPath)) {
                Files.delete(fullPath);
            }
        } catch (IOException e) {
            log.warn("Erreur lors de la suppression du fichier: {}", e.getMessage());
        }
    }

    public Path getFilePath(String directory, String fileName) {
        Path filePath = Paths.get(uploadDir, directory, fileName).normalize();
        // Prevent path traversal
        Path uploadBase = Paths.get(uploadDir).normalize();
        if (!filePath.startsWith(uploadBase)) {
            throw new BadRequestException("Path traversal detected");
        }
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

        // SECURITY: the client-supplied Content-Type header is not trusted;
        // the file's magic bytes are validated against the declared type.
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Type de fichier non autorisé: " + contentType
                    + ". Types autorisés: images (JPEG, PNG, GIF), PDF, documents Word et Excel");
        }

        if (!matchesMagicBytes(file, contentType)) {
            throw new BadRequestException("Le contenu du fichier ne correspond pas à son type déclaré");
        }
    }

    private boolean matchesMagicBytes(MultipartFile file, String contentType) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] header = inputStream.readNBytes(8);
            if (header.length < 4) {
                return false;
            }
            return switch (contentType) {
                case "image/jpeg" -> header[0] == (byte) 0xFF && header[1] == (byte) 0xD8 && header[2] == (byte) 0xFF;
                case "image/png" -> (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47;
                case "image/gif" -> header[0] == 'G' && header[1] == 'I' && header[2] == 'F' && header[3] == '8';
                case "application/pdf" -> header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F';
                case "application/msword",
                     "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                     "application/vnd.ms-excel",
                     "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" ->
                        header[0] == 'P' && header[1] == 'K' && header[2] == 0x03 && header[3] == 0x04;
                default -> false;
            };
        } catch (IOException e) {
            return false;
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex >= 0) {
            String extension = filename.substring(lastDotIndex).toLowerCase();
            // SECURITY: only keep the extension when it is a known safe one;
            // anything else (e.g. .jsp, .html, .svg) is dropped so the stored
            // name can never carry a dangerous suffix.
            if (Set.of(".jpg", ".jpeg", ".png", ".gif", ".pdf", ".doc", ".docx", ".xls", ".xlsx").contains(extension)) {
                return extension;
            }
            return "";
        }
        return "";
    }
}
