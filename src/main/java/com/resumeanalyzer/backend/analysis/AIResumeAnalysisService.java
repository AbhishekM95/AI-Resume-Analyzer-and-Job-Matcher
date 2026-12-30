
package com.resumeanalyzer.backend.analysis;

import org.springframework.stereotype.Service;

@Service
public class AIResumeAnalysisService {

    private final GeminiAIService geminiAIService;

    public AIResumeAnalysisService(GeminiAIService geminiAIService) {
        this.geminiAIService = geminiAIService;
    }

    public String analyzeResume(String resumeText) {

        if (resumeText == null || resumeText.isBlank()) {
            return "Resume text is empty. Please upload a valid resume.";
        }

        String prompt = """
                You are an expert resume reviewer and career advisor.

                Analyze the following resume in detail.

                Provide your analysis in these sections:

                1. Overall Resume Score (out of 100)
                2. Resume Summary
                3. Key Strengths
                4. Missing Skills
                5. Weaknesses
                6. Technical Skills Analysis
                7. ATS Compatibility
                8. Suggestions for Improvement
                9. Recommended Job Roles
                10. Final Verdict

                Keep the analysis practical, honest, and suitable for a student or fresher.

                Do not invent information that is not present in the resume.

                Resume:
                """ + resumeText;

        return geminiAIService.generateResponse(prompt);
    }
}
