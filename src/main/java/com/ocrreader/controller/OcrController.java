package com.ocrreader.controller;

import com.ocrreader.dto.OcrResultResponse;
import com.ocrreader.entity.OcrResult;
import com.ocrreader.service.OcrService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/ocr")
public class OcrController {

    private final OcrService ocrService;

    public OcrController(OcrService ocrService) {
        this.ocrService = ocrService;
    }

    @PostMapping("/upload")
    public ResponseEntity<OcrResultResponse> uploadImage(@RequestParam("file") MultipartFile file) {
        OcrResult result = ocrService.processImage(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(OcrResultResponse.from(result));
    }

    @GetMapping("/results")
    public ResponseEntity<List<OcrResultResponse>> getAllResults() {
        List<OcrResultResponse> results = ocrService.getAllResults()
                .stream()
                .map(OcrResultResponse::from)
                .toList();
        return ResponseEntity.ok(results);
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<OcrResultResponse> getResultById(@PathVariable Long id) {
        return ocrService.getResultById(id)
                .map(result -> ResponseEntity.ok(OcrResultResponse.from(result)))
                .orElse(ResponseEntity.notFound().build());
    }
}
