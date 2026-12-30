
package com.resumeanalyzer.backend.analysis;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class SkillExtractionService {

    private final List<String> skills = List.of(
            "Java",
            "Python",
            "C++",
            "C",
            "C#",
            "JavaScript",
            "TypeScript",
            "HTML",
            "CSS",
            "React",
            "Node.js",
            "Spring Boot",
            "Spring",
            "MySQL",
            "SQL",
            "MongoDB",
            "PostgreSQL",
            "Oracle",
            "Git",
            "GitHub",
            "Docker",
            "Kubernetes",
            "AWS",
            "Azure",
            "Machine Learning",
            "Deep Learning",
            "Artificial Intelligence",
            "Data Science",
            "Data Structures",
            "Algorithms",
            "OOP",
            "Object Oriented Programming",
            "REST API",
            "Hibernate",
            "JDBC",
            "Linux",
            "Excel"
    );

    public List<String> extractSkills(String resumeText) {

        List<String> extractedSkills = new ArrayList<>();

        if (resumeText == null || resumeText.isBlank()) {
            return extractedSkills;
        }

        String text = resumeText.toLowerCase();

        for (String skill : skills) {

            String skillPattern = Pattern.quote(skill.toLowerCase());

            // Match skill as a complete word or phrase
            Pattern pattern = Pattern.compile(
                    "(?<![a-zA-Z0-9])" + skillPattern +
                            "(?![a-zA-Z0-9])"
            );

            if (pattern.matcher(text).find()) {
                extractedSkills.add(skill);
            }
        }

        return extractedSkills;
    }
}

