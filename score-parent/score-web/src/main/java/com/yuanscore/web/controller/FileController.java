package com.yuanscore.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@ConditionalOnProperty(name = "storage.type", havingValue = "local")
public class FileController {

    private final Path basePath;

    public FileController(@Value("${storage.local-path:./uploads}") String localPath) {
        this.basePath = Paths.get(localPath).toAbsolutePath();
    }

    @GetMapping("/api/v1/files/scores/{datePath}/{filename}")
    public ResponseEntity<InputStreamResource> serveFile(
            @PathVariable String datePath,
            @PathVariable String filename) throws IOException {
        Path file = basePath.resolve("scores").resolve(datePath).resolve(filename);
        if (!Files.exists(file)) {
            return ResponseEntity.notFound().build();
        }
        String contentType = filename.endsWith(".mid") ? "audio/midi" : "text/plain";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(new InputStreamResource(Files.newInputStream(file)));
    }
}
