package com.example.Flightaddfile.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FilesStorageService {

    // Initialize storage directory
    void init();
    // Save uploaded file to disk
    void save(MultipartFile file);
    // Load file as Resource for download --look up
    Resource load(String filename);
}