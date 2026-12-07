package com.hivecortex.ai;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChunkingServiceTest {

    private final ChunkingService chunkingService = new ChunkingService();

    @Test
    @DisplayName("Blank or null input returns empty chunk list")
    void blankInputReturnsEmptyList() {
        assertTrue(chunkingService.chunkText(null).isEmpty());
        assertTrue(chunkingService.chunkText("   \n\t ").isEmpty());
    }

    @Test
    @DisplayName("Multi-paragraph prose splits at sentence boundaries with overlap and zero mid-sentence cuts")
    void splitsAtSentenceBoundariesWithOverlap() {
        String s1 = "Authentication uses stateless JWT tokens signed with HMAC-SHA256.";
        String s2 = "Every incoming request passes through JwtAuthenticationFilter before reaching controllers.";
        String s3 = "Project managers have full write privileges across epics, sprints, and milestones.";
        String s4 = "Developers can inspect assigned tasks and update workflow statuses.";
        String s5 = "Stakeholders remain strictly read-only across all project resources.";

        String doc = String.join(" ", s1, s2, s3, s4, s5);

        // Use a compact target size (~190 chars) to force multiple chunks while checking sentence boundaries
        List<ChunkingService.TextChunk> chunks = chunkingService.chunkText(doc, 190, 300, 90);

        assertTrue(chunks.size() >= 3, "Expected multiple chunks for test prose");

        for (int i = 0; i < chunks.size(); i++) {
            ChunkingService.TextChunk chunk = chunks.get(i);
            assertEquals(i, chunk.index());
            assertTrue(chunk.tokenEstimate() > 0);
            // Every chunk must end cleanly at a sentence period
            assertTrue(chunk.content().endsWith("."),
                    "Chunk " + i + " should end at a sentence boundary: " + chunk.content());
        }

        // Verify consecutive chunks overlap by containing at least one shared sentence
        boolean foundOverlap = false;
        for (int i = 0; i < chunks.size() - 1; i++) {
            String prev = chunks.get(i).content();
            String next = chunks.get(i + 1).content();
            if (prev.contains(s2) && next.contains(s2) || prev.contains(s3) && next.contains(s3) || prev.contains(s4) && next.contains(s4)) {
                foundOverlap = true;
                break;
            }
        }
        assertTrue(foundOverlap, "Expected overlapping context between consecutive chunks");
    }

    @Test
    @DisplayName("Overlong single sentence falls back cleanly to word boundaries")
    void longSentenceSplitsOnWordBoundaries() {
        String longSentence = ("architecture dependency verification pipeline integration deployment ").repeat(12).trim() + ".";
        List<ChunkingService.TextChunk> chunks = chunkingService.chunkText(longSentence, 120, 120, 30);

        assertTrue(chunks.size() > 1);
        for (ChunkingService.TextChunk chunk : chunks) {
            assertTrue(chunk.content().length() <= 120);
            assertFalse(chunk.content().startsWith(" "));
            assertFalse(chunk.content().endsWith(" "));
        }
    }
}
