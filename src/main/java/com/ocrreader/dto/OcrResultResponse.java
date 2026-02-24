package com.ocrreader.dto;

import com.ocrreader.entity.OcrResult;
import java.time.LocalDateTime;

public record OcrResultResponse(
        Long id,
        String fileName,
        String extractedText,
        LocalDateTime createdAt
) {
    public static OcrResultResponse from(OcrResult entity) {
        return new OcrResultResponse(
                entity.getId(),
                entity.getFileName(),
                entity.getExtractedText(),
                entity.getCreatedAt()
        );
    }
}
