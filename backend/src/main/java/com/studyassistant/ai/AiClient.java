package com.studyassistant.ai;

import java.util.List;

public interface AiClient {
    String chat(String systemPrompt, String userPrompt);
    String describeImage(String systemPrompt, String userPrompt, String mimeType, String base64Image);
    List<Double> embed(String input);
}
