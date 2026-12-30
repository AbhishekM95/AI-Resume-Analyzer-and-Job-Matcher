package com.resumeanalyzer.backend.analysis;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SkillRecommendationService {

    public Map<String, String> getRecommendations(List<String> missingSkills) {

        Map<String, String> recommendations = new LinkedHashMap<>();

        for (String skill : missingSkills) {

            String recommendation = getRecommendationForSkill(skill);

            recommendations.put(skill, recommendation);
        }

        return recommendations;
    }

    private String getRecommendationForSkill(String skill) {

        switch (skill.toLowerCase()) {

            case "java":
                return "Learn Java basics, OOP, collections, exception handling, and multithreading.";

            case "spring boot":
                return "Learn Spring Boot, REST APIs, dependency injection, and Spring Data JPA.";

            case "sql":
            case "mysql":
                return "Learn SQL queries, joins, subqueries, normalization, and database design.";

            case "python":
                return "Learn Python basics, functions, OOP, collections, and useful libraries.";

            case "c":
            case "c++":
                return "Learn programming fundamentals, pointers, data structures, and memory management.";

            case "html":
                return "Learn HTML elements, forms, tables, semantic HTML, and webpage structure.";

            case "css":
                return "Learn selectors, flexbox, grid, responsive design, and CSS styling.";

            case "javascript":
                return "Learn variables, functions, DOM manipulation, ES6, promises, and async JavaScript.";

            case "react":
                return "Learn React components, props, state, hooks, and API integration.";

            case "git":
            case "github":
                return "Learn Git commands, branching, commits, merging, and GitHub collaboration.";

            case "mongodb":
                return "Learn MongoDB collections, documents, CRUD operations, and aggregation.";

            case "docker":
                return "Learn Docker images, containers, Dockerfiles, and container deployment.";

            case "aws":
                return "Learn AWS fundamentals, EC2, S3, IAM, and cloud deployment.";

            default:
                return "Research this skill, learn its fundamentals, practice with hands-on exercises, and build a small project using it.";
        }
    }
}