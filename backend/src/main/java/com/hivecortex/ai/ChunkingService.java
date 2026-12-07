package com.hivecortex.ai;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Splits extracted document text into overlapping, boundary-aware chunks ready for embedding.
 *
 * <p>Chunking parameters & rationale:</p>
 * <ul>
 *   <li><strong>Target chunk size (900 chars, ~200-250 tokens):</strong> Keeps each chunk tightly focused
 *       on a single section or topic, fitting comfortably within Gemini's embedding input window while
 *       giving high cosine-similarity precision during top-k RAG retrieval.</li>
 *   <li><strong>Hard max chunk size (1200 chars):</strong> Bounds overly long single sentences.</li>
 *   <li><strong>Overlap (~150 chars):</strong> Carries trailing whole sentences (or words) into the
 *       following chunk so facts spanning a paragraph or section transition are not lost.</li>
 * </ul>
 */
@Service
public class ChunkingService {

    public static final int DEFAULT_TARGET_CHUNK_CHARS = 900;
    public static final int DEFAULT_MAX_CHUNK_CHARS = 1200;
    public static final int DEFAULT_OVERLAP_CHARS = 150;

    private static final Pattern SENTENCE_SPLIT_PATTERN = Pattern.compile("(?<=[.!?])\\s+");

    public record TextChunk(int index, String content, int tokenEstimate) {
    }

    public List<TextChunk> chunkText(String text) {
        return chunkText(text, DEFAULT_TARGET_CHUNK_CHARS, DEFAULT_MAX_CHUNK_CHARS, DEFAULT_OVERLAP_CHARS);
    }

    public List<TextChunk> chunkText(String text, int targetChars, int maxChars, int overlapChars) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }

        List<String> units = splitIntoSemanticUnits(text.trim(), maxChars);
        if (units.isEmpty()) {
            return Collections.emptyList();
        }

        List<TextChunk> chunks = new ArrayList<>();
        int startIdx = 0;
        int chunkNumber = 0;

        while (startIdx < units.size()) {
            StringBuilder current = new StringBuilder();
            int endIdx = startIdx;

            while (endIdx < units.size()) {
                String unit = units.get(endIdx);
                int candidateLength = current.isEmpty()
                        ? unit.length()
                        : current.length() + 1 + unit.length();

                if (!current.isEmpty() && candidateLength > targetChars) {
                    // Stop at targetChars unless nothing was added yet
                    break;
                }
                if (!current.isEmpty()) {
                    current.append(' ');
                }
                current.append(unit);
                endIdx++;
            }

            String chunkContent = current.toString().trim();
            if (!chunkContent.isEmpty()) {
                int tokenEstimate = estimateTokens(chunkContent);
                chunks.add(new TextChunk(chunkNumber++, chunkContent, tokenEstimate));
            }

            if (endIdx >= units.size()) {
                break;
            }

            // Rewind by whole units up to overlapChars to preserve cross-boundary context
            int overlapAccumulated = 0;
            int nextStart = endIdx;
            while (nextStart > startIdx + 1 && overlapAccumulated < overlapChars) {
                int candidateIdx = nextStart - 1;
                int unitLen = units.get(candidateIdx).length();
                if (overlapAccumulated + unitLen > overlapChars && nextStart < endIdx) {
                    break;
                }
                overlapAccumulated += unitLen + 1;
                nextStart = candidateIdx;
            }
            // Always guarantee forward progress
            if (nextStart <= startIdx) {
                nextStart = endIdx;
            }
            startIdx = nextStart;
        }

        return chunks;
    }

    private List<String> splitIntoSemanticUnits(String text, int maxUnitChars) {
        List<String> units = new ArrayList<>();
        String[] paragraphs = text.split("\\n{2,}");

        for (String paragraph : paragraphs) {
            String cleanedPara = paragraph.replaceAll("\\s+", " ").trim();
            if (cleanedPara.isEmpty()) {
                continue;
            }

            String[] sentences = SENTENCE_SPLIT_PATTERN.split(cleanedPara);
            for (String sentence : sentences) {
                String trimmedSentence = sentence.trim();
                if (trimmedSentence.isEmpty()) {
                    continue;
                }
                if (trimmedSentence.length() <= maxUnitChars) {
                    units.add(trimmedSentence);
                } else {
                    units.addAll(splitLongSentenceOnWordBoundaries(trimmedSentence, maxUnitChars));
                }
            }
        }
        return units;
    }

    private List<String> splitLongSentenceOnWordBoundaries(String sentence, int maxChars) {
        List<String> parts = new ArrayList<>();
        int cursor = 0;
        while (cursor < sentence.length()) {
            int limit = Math.min(cursor + maxChars, sentence.length());
            if (limit < sentence.length()) {
                int lastSpace = sentence.lastIndexOf(' ', limit);
                if (lastSpace > cursor) {
                    limit = lastSpace;
                }
            }
            String piece = sentence.substring(cursor, limit).trim();
            if (!piece.isEmpty()) {
                parts.add(piece);
            }
            cursor = limit;
            while (cursor < sentence.length() && sentence.charAt(cursor) == ' ') {
                cursor++;
            }
        }
        return parts;
    }

    public static int estimateTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(text.length() / 4.0));
    }
}
