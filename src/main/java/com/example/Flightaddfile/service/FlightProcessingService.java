package com.example.Flightaddfile.service;
import com.example.Flightaddfile.dto.ErrorDetail;
import com.example.Flightaddfile.dto.UploadResponse;
import com.example.Flightaddfile.model.Flight;
import com.example.Flightaddfile.repository.FlightRepository;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class FlightProcessingService {

    @Autowired
    private FlightRepository flightRepository;
    @Autowired
    private Validator validator;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UploadResponse processFlightFile(MultipartFile file) {
        List<ErrorDetail> errors = new ArrayList<>();
        int total = 0;
        int saved = 0;
        int skippedDuplicates = 0;

        try (InputStream inputStream = file.getInputStream();
             JsonParser jsonParser = objectMapper.getFactory().createParser(inputStream)) {

            // Check if the JSON starts with an array
            if (jsonParser.nextToken() != JsonToken.START_ARRAY) {
                throw new RuntimeException("Expected JSON array format");
            }
            int index = 0;
            // Stream through each object in the array
            while (jsonParser.nextToken() != JsonToken.END_ARRAY) {
                total++;
                try {
                    // Parse current JSON object into Flight
                    Flight flight = objectMapper.readValue(jsonParser, Flight.class);
                    Set<ConstraintViolation<Flight>> violations = validator.validate(flight);

                    if (!violations.isEmpty()) {
                        // Collect validation errors
                        StringBuilder errorMsg = new StringBuilder();
                        for (ConstraintViolation<Flight> violation : violations) {
                            errorMsg.append(violation.getMessage()).append("; ");
                        }
                        errors.add(new ErrorDetail(index, flight.getFlightNumber(),
                                errorMsg.toString().trim()));
                    } else {
                        // Check for duplicate
                        if (flightRepository.existsByFlightNumber(flight.getFlightNumber())) {
                            skippedDuplicates++;
                        } else {
                            // Save valid flight
                            flightRepository.save(flight);
                            saved++;
                        }
                    }
                } catch (Exception e) {
                    // Handle parsing errors
                    errors.add(new ErrorDetail(index, null,
                            "Failed to parse flight: " + e.getMessage()));
                }
                index++;
            }
        } catch (Exception e) {
            throw new RuntimeException("Error processing file: " + e.getMessage());
        }
        return new UploadResponse(total, saved, skippedDuplicates, errors);
    }
}