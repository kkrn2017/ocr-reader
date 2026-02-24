package com.ocrreader.controller;

import com.ocrreader.entity.OcrResult;
import com.ocrreader.exception.OcrProcessingException;
import com.ocrreader.service.OcrService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OcrController.class)
class OcrControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OcrService ocrService;

    @Test
    void uploadImage_shouldReturn201WithResult() throws Exception {
        OcrResult result = new OcrResult("test.png", "Hello World");
        result.setId(1L);
        when(ocrService.processImage(any())).thenReturn(result);

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.png", "image/png", "fake image data".getBytes());

        mockMvc.perform(multipart("/api/ocr/upload").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fileName").value("test.png"))
                .andExpect(jsonPath("$.extractedText").value("Hello World"));
    }

    @Test
    void uploadImage_shouldReturn400WhenProcessingFails() throws Exception {
        when(ocrService.processImage(any()))
                .thenThrow(new OcrProcessingException("File must be an image (received: text/plain)"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "not an image".getBytes());

        mockMvc.perform(multipart("/api/ocr/upload").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("File must be an image (received: text/plain)"));
    }

    @Test
    void getAllResults_shouldReturnListOfResults() throws Exception {
        OcrResult result = new OcrResult("test.png", "Hello World");
        result.setId(1L);
        when(ocrService.getAllResults()).thenReturn(List.of(result));

        mockMvc.perform(get("/api/ocr/results"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].fileName").value("test.png"));
    }

    @Test
    void getResultById_shouldReturnResult() throws Exception {
        OcrResult result = new OcrResult("test.png", "Hello World");
        result.setId(1L);
        when(ocrService.getResultById(1L)).thenReturn(Optional.of(result));

        mockMvc.perform(get("/api/ocr/results/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.extractedText").value("Hello World"));
    }

    @Test
    void getResultById_shouldReturn404WhenNotFound() throws Exception {
        when(ocrService.getResultById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ocr/results/999"))
                .andExpect(status().isNotFound());
    }
}
