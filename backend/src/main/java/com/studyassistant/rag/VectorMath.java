package com.studyassistant.rag;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VectorMath {
    public double cosine(List<Double> a, List<Double> b) {
        double dot = 0;
        double magA = 0;
        double magB = 0;
        int n = Math.min(a.size(), b.size());
        for (int i = 0; i < n; i++) {
            dot += a.get(i) * b.get(i);
            magA += a.get(i) * a.get(i);
            magB += b.get(i) * b.get(i);
        }
        if (magA == 0 || magB == 0) {
            return 0;
        }
        return dot / (Math.sqrt(magA) * Math.sqrt(magB));
    }
}
