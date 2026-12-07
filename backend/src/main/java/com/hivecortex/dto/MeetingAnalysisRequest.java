package com.hivecortex.dto;

import jakarta.validation.constraints.NotBlank;

public class MeetingAnalysisRequest {

    private String title;

    @NotBlank(message = "Meeting transcript is required.")
    private String rawTranscript;

    public MeetingAnalysisRequest() {
    }

    public MeetingAnalysisRequest(String title, String rawTranscript) {
        this.title = title;
        this.rawTranscript = rawTranscript;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRawTranscript() {
        return rawTranscript;
    }

    public void setRawTranscript(String rawTranscript) {
        this.rawTranscript = rawTranscript;
    }
}
