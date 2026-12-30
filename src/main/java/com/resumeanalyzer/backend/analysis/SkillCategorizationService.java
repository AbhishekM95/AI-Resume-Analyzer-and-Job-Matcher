package com.resumeanalyzer.backend.analysis;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SkillCategorizationService {

    private final Map<String, List<String>> skillCategories =
            new LinkedHashMap<>();

    public SkillCategorizationService() {

        skillCategories.put("Programming Languages", List.of(
                "Java",
                "Python",
                "C",
                "C++",
                "C#",
                "JavaScript",
                "TypeScript"
        ));

        skillCategories.put("Frameworks & Libraries", List.of(
                "Spring Boot",
                "Spring",
                "React",
                "Node.js",
                "Hibernate"
        ));

        skillCategories.put("Web Technologies", List.of(
                "HTML",
                "CSS",
                "REST API",
                "JDBC"
        ));

        skillCategories.put("Databases", List.of(
                "MySQL",
                "SQL",
                "MongoDB",
                "PostgreSQL",
                "Oracle"
        ));

        skillCategories.put("Tools & Platforms", List.of(
                "Git",
                "GitHub",
                "Docker",
                "Kubernetes",
                "AWS",
                "Azure",
                "Linux",
                "Excel"
        ));

        skillCategories.put("AI & Data Science", List.of(
                "Machine Learning",
                "Deep Learning",
                "Artificial Intelligence",
                "Data Science"
        ));

        skillCategories.put("Core Computer Science", List.of(
                "Data Structures",
                "Algorithms",
                "OOP",
                "Object Oriented Programming"
        ));
    }

    public Map<String, List<String>> categorizeSkills(
            List<String> extractedSkills) {

        Map<String, List<String>> categorizedSkills =
                new LinkedHashMap<>();

        // Create empty category lists
        for (String category : skillCategories.keySet()) {
            categorizedSkills.put(category, new ArrayList<>());
        }

        // Assign extracted skills to their categories
        for (String skill : extractedSkills) {

            for (Map.Entry<String, List<String>> entry
                    : skillCategories.entrySet()) {

                if (entry.getValue().stream()
                        .anyMatch(s -> s.equalsIgnoreCase(skill))) {

                    categorizedSkills.get(entry.getKey()).add(skill);
                    break;
                }
            }
        }

        // Remove categories that contain no skills
        categorizedSkills.entrySet().removeIf(
                entry -> entry.getValue().isEmpty()
        );

        return categorizedSkills;
    }
}