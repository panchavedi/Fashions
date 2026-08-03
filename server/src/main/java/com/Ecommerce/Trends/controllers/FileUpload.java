package com.Ecommerce.Trends.controllers;

import com.Ecommerce.Trends.services.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for handling file upload operations.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/file")
public class FileUpload {

    @Autowired
    private FileUploadService fileUploadService;

    /**
     * Uploads a file to the configured storage zone.
     */
    @PostMapping
    public ResponseEntity<?> fileUpload(@RequestParam(value = "file", required = true) MultipartFile file,
                                        @RequestParam(value = "fileName", required = true) String fileName) {
        int responseCode = fileUploadService.uploadFile(file, fileName);
        HttpStatus resultStatus = (responseCode == 201) ? HttpStatus.CREATED : HttpStatus.INTERNAL_SERVER_ERROR;
        return new ResponseEntity<>(resultStatus);
    }
}
