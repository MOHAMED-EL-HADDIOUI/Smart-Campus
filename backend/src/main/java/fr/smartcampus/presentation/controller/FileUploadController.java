package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.FileUploadService;
import fr.smartcampus.shared.dto.response.FileUploadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

import fr.smartcampus.shared.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/v1/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "File upload and management")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload a file")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "File uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file or file too large")
    })
    public ResponseEntity<FileUploadResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "directory", defaultValue = "general") String directory) {
        FileUploadResponse response = fileUploadService.uploadFile(file, directory);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{directory}/{filename}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete a file")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "File deleted successfully"),
            @ApiResponse(responseCode = "404", description = "File not found")
    })
    public ResponseEntity<Void> deleteFile(
            @PathVariable String directory,
            @PathVariable String filename) {
        fileUploadService.deleteFile(directory + "/" + filename);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{directory}/{filename}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Serve a file")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File returned successfully"),
            @ApiResponse(responseCode = "404", description = "File not found")
    })
    public ResponseEntity<Resource> serveFile(
            @PathVariable String directory,
            @PathVariable String filename) {
        try {
            Path filePath = fileUploadService.getFilePath(directory, filename);
            try {
                Path uploadBase = Paths.get(uploadDir).toRealPath();
                Path resolved = filePath.toRealPath();
                if (!resolved.startsWith(uploadBase)) {
                    throw new BadRequestException("Path traversal detected");
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to resolve file path", e);
            }
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = determineContentType(filename);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private String determineContentType(String filename) {
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (filename.endsWith(".png")) {
            return "image/png";
        } else if (filename.endsWith(".gif")) {
            return "image/gif";
        } else if (filename.endsWith(".pdf")) {
            return "application/pdf";
        } else if (filename.endsWith(".doc") || filename.endsWith(".docx")) {
            return "application/msword";
        } else if (filename.endsWith(".xls") || filename.endsWith(".xlsx")) {
            return "application/vnd.ms-excel";
        }
        return "application/octet-stream";
    }
}
