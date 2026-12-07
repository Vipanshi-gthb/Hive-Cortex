package com.hivecortex.ai;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Extracts normalized plain text from uploaded PDF (Apache PDFBox 3.x) and text/markdown files.
 * Throws TextExtractionException on corrupt binaries, unsupported encodings, or empty content.
 */
@Service
public class TextExtractionService {

    public static class TextExtractionException extends RuntimeException {
        public TextExtractionException(String message) {
            super(message);
        }

        public TextExtractionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public String extractText(Path filePath, String originalFileName, String contentType) {
        if (filePath == null || !Files.exists(filePath)) {
            throw new TextExtractionException("Stored file does not exist for text extraction.");
        }

        String lowerName = originalFileName != null ? originalFileName.toLowerCase(Locale.ROOT) : "";
        boolean isPdf = lowerName.endsWith(".pdf")
                || (contentType != null && contentType.equalsIgnoreCase("application/pdf"));

        String rawText;
        if (isPdf) {
            rawText = extractPdf(filePath);
        } else {
            rawText = extractPlainText(filePath);
        }

        String normalized = normalizeText(rawText);
        if (normalized.isBlank()) {
            throw new TextExtractionException(
                    "Extracted document text is empty (scanned/image-only PDF or empty content)."
            );
        }
        return normalized;
    }

    private String extractPdf(Path filePath) {
        try (PDDocument document = Loader.loadPDF(filePath.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        } catch (IOException e) {
            throw new TextExtractionException("Failed to extract text from PDF: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new TextExtractionException("Corrupt or unreadable PDF document: " + e.getMessage(), e);
        }
    }

    private String extractPlainText(Path filePath) {
        try {
            byte[] bytes = Files.readAllBytes(filePath);
            // Reject binary NUL bytes inside plain text files
            for (byte b : bytes) {
                if (b == 0) {
                    throw new TextExtractionException("Unsupported binary content in plain text file.");
                }
            }
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            CharBuffer decoded = decoder.decode(ByteBuffer.wrap(bytes));
            return decoded.toString();
        } catch (CharacterCodingException e) {
            throw new TextExtractionException("Unsupported or invalid UTF-8 text encoding.", e);
        } catch (IOException e) {
            throw new TextExtractionException("Failed to read plain text file: " + e.getMessage(), e);
        }
    }

    private String normalizeText(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
