package com.hivecortex.ai;

import com.hivecortex.ai.exception.AiResponseException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class StructuredOutputServiceTest {

    static class SampleTestDto {
        private String a;
        private int b;

        public SampleTestDto() {}
        public SampleTestDto(String a, int b) { this.a = a; this.b = b; }
        public String getA() { return a; }
        public void setA(String a) { this.a = a; }
        public int getB() { return b; }
        public void setB(int b) { this.b = b; }
    }

    @Test
    @DisplayName("Successfully parses valid JSON on first attempt")
    void parsesValidJsonFirstAttempt() {
        GeminiClient mockClient = mock(GeminiClient.class);
        when(mockClient.generateJson(anyString(), anyString()))
                .thenReturn("{\"a\": \"success\", \"b\": 42}");

        StructuredOutputService service = new StructuredOutputService(mockClient);

        SampleTestDto result = service.execute(
                "system", "prompt", SampleTestDto.class, dto -> dto.getB() == 42
        );

        assertThat(result).isNotNull();
        assertThat(result.getA()).isEqualTo("success");
        assertThat(result.getB()).isEqualTo(42);
        verify(mockClient, times(1)).generateJson(anyString(), anyString());
    }

    @Test
    @DisplayName("Retries once on malformed first response and succeeds on second attempt")
    void retriesOnceOnMalformedJsonAndSucceeds() {
        GeminiClient mockClient = mock(GeminiClient.class);
        when(mockClient.generateJson(anyString(), anyString()))
                .thenReturn("NOT_VALID_JSON") // First attempt fails
                .thenReturn("{\"a\": \"recovered\", \"b\": 100}"); // Second attempt succeeds

        StructuredOutputService service = new StructuredOutputService(mockClient);

        SampleTestDto result = service.execute(
                "system", "prompt", SampleTestDto.class, dto -> dto.getA() != null
        );

        assertThat(result).isNotNull();
        assertThat(result.getA()).isEqualTo("recovered");
        assertThat(result.getB()).isEqualTo(100);
        verify(mockClient, times(2)).generateJson(anyString(), anyString());
    }

    @Test
    @DisplayName("Throws typed AiResponseException when both attempts return malformed output")
    void throwsTypedAiResponseExceptionWhenBothFail() {
        GeminiClient mockClient = mock(GeminiClient.class);
        when(mockClient.generateJson(anyString(), anyString()))
                .thenReturn("BAD_1")
                .thenReturn("BAD_2");

        StructuredOutputService service = new StructuredOutputService(mockClient);

        assertThatThrownBy(() ->
                service.execute("system", "prompt", SampleTestDto.class, null)
        ).isInstanceOf(AiResponseException.class)
         .hasMessageContaining("AI generated response did not conform to the expected format");

        verify(mockClient, times(2)).generateJson(anyString(), anyString());
    }

    @Test
    @DisplayName("Cleans markdown code fences before deserializing")
    void cleansMarkdownCodeFences() {
        GeminiClient mockClient = mock(GeminiClient.class);
        when(mockClient.generateJson(anyString(), anyString()))
                .thenReturn("```json\n{\"a\": \"fenced\", \"b\": 99}\n```");

        StructuredOutputService service = new StructuredOutputService(mockClient);

        SampleTestDto result = service.execute(
                "system", "prompt", SampleTestDto.class, null
        );

        assertThat(result).isNotNull();
        assertThat(result.getA()).isEqualTo("fenced");
        assertThat(result.getB()).isEqualTo(99);
    }
}
