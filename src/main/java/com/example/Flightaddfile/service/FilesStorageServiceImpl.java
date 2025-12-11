package com.example.Flightaddfile.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FilesStorageServiceImpl implements FilesStorageService {
    @Value("${file.upload.dir}")
    private String uploadDir;
    private Path root;
    @Override
    public void init() {
        try {
            root = Paths.get(uploadDir);
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize folder for upload!");
        }
    }
    @Override
    public void save(MultipartFile file) {
        try {
            if (root == null) {
                root = Paths.get(uploadDir);
            }
            // Use REPLACE_EXISTING to overwrite if file already exists -- >standard
            Files.copy(file.getInputStream(),
                    this.root.resolve(file.getOriginalFilename()),
                    StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new RuntimeException("Could not save file: " + e.getMessage());
        }
    }
    @Override
    public Resource load(String filename) {
        try {
            if (root == null) {
                root = Paths.get(uploadDir);
            }
            Path file = root.resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read the file!");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }
}