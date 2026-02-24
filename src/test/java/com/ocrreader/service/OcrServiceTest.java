package com.ocrreader.service;

import com.ocrreader.exception.OcrProcessingException;
import com.ocrreader.repository.OcrResultRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class OcrServiceTest {

    @Mock
    private OcrResultRepository repository;

    @Test
    void processImage_shouldRejectEmptyFile() {
        OcrService service = new OcrService(repository);
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.png", "image/png", new byte[0]);

        OcrProcessingException ex = assertThrows(OcrProcessingException.class,
                () -> service.processImage(emptyFile));
        assertEquals("Uploaded file is empty", ex.getMessage());
    }

    @Test
    void processImage_shouldRejectNonImageFile() {
        OcrService service = new OcrService(repository);
        MockMultipartFile textFile = new MockMultipartFile(
                "file", "test.txt", "text/plain", "not an image".getBytes());

        OcrProcessingException ex = assertThrows(OcrProcessingException.class,
                () -> service.processImage(textFile));
        assertEquals("File must be an image (received: text/plain)", ex.getMessage());
    }
}
