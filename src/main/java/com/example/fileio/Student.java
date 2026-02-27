package com.example.fileio;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Student {
    private String name;
    private Map<String, Integer> grades = new HashMap<>();

    public Student(String name) {
        this.name = name;
    }

    public double getAvgGrade() {
        return grades.values().stream()
                .mapToDouble(Integer::doubleValue)
                .average()
                .orElse(0.0);
    }

    public Set<String> getSubjects() {
        return grades.keySet();
    }

    public Map<String, Integer> getGrades() {
        return grades;
    }

    public int getGrade(String subject) {
        return grades.get(subject);
    }

    public void setGrade(String subject, int grade) {
        grades.put(subject, grade);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
