package com.studyassistant.ai;

import org.springframework.stereotype.Component;

@Component
public class SummarizationAgent {
    private final AiClient aiClient;

    public SummarizationAgent(AiClient aiClient) {
        this.aiClient = aiClient;
    }

    public String summarize(String text) {
        String studyText = text == null ? "" : text;
        if (studyText.length() > 18000) {
            studyText = studyText.substring(0, 18000);
        }
        return aiClient.chat(
                "You are a precise study note generator. Return concise markdown notes with headings, bullet points, formulas, and exam tips.",
                "Create high-quality study notes from this material:\n\n" + studyText
        );
    }
}
