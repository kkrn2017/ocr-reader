package com.ocrreader.service;

import com.ocrreader.entity.OcrResult;
import com.ocrreader.exception.OcrProcessingException;
import com.ocrreader.repository.OcrResultRepository;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class OcrService {

    private final Tesseract tesseract;
    private final OcrResultRepository repository;

    public OcrService(OcrResultRepository repository) {
        this.repository = repository;
        this.tesseract = new Tesseract();
        this.tesseract.setDatapath("/opt/homebrew/share/tessdata/");
        this.tesseract.setLanguage("eng");
    }

    public OcrResult processImage(MultipartFile file) {
        validateFile(file);

        File tempFile = null;
        try {
            tempFile = File.createTempFile("ocr_", "_" + file.getOriginalFilename());
            file.transferTo(tempFile);

            String extractedText = tesseract.doOCR(tempFile);
            OcrResult result = new OcrResult(file.getOriginalFilename(), extractedText.trim());
            return repository.save(result);
        } catch (TesseractException e) {
            throw new OcrProcessingException("Failed to extract text from image", e);
        } catch (IOException e) {
            throw new OcrProcessingException("Failed to process uploaded file", e);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    public List<OcrResult> getAllResults() {
        return repository.findAll();
    }

    public Optional<OcrResult> getResultById(Long id) {
        return repository.findById(id);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new OcrProcessingException("Uploaded file is empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new OcrProcessingException("File must be an image (received: " + contentType + ")");
        }
    }
}
