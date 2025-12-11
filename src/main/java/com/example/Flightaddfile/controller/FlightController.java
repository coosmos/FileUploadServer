package com.example.Flightaddfile.controller;


import com.example.Flightaddfile.dto.UploadResponse;
import com.example.Flightaddfile.service.FilesStorageService;
import com.example.Flightaddfile.service.FlightProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/flights")
@CrossOrigin(origins = "*")
public class FlightController {

    @Autowired
    private FilesStorageService storageService;

    @Autowired
    private FlightProcessingService flightProcessingService;

    /**
     * Upload JSON file and process flights
     * POST /api/flights/upload-json
     */
    @PostMapping("/upload-json")
    public ResponseEntity<UploadResponse> uploadJsonFile(@RequestParam("file") MultipartFile file) {

        // Validate file
        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        // Check if file is JSON
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.endsWith(".json")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        try {
            // Save file to disk
            storageService.save(file);

            // Process the JSON file (parse, validate, save to MongoDB)
            UploadResponse response = flightProcessingService.processFlightFile(file);

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Download uploaded file by filename
     * GET /api/flights/files/{filename}
     */
    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        try {
            Resource file = storageService.load(filename);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + file.getFilename() + "\"")
                    .body(file);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
}