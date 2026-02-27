package com.example.fileio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Report {
    public static final String REPORT_FILE_NAME = "report.txt";
    public static final double EPSILON = 1e-9;

    public static String create(List<Student> students) {
        if (students.isEmpty()) {
            return "No data";
        }

        var sb = new StringBuilder();

        var avgGrades = calcAvgGrades(students);
        for (var entry : avgGrades.entrySet()) {
            String subject = entry.getKey();
            double grade = entry.getValue();
            sb.append("%s - %.2f\n".formatted(subject, grade));
        }
        sb.append("\n");

        var bestStudents = calcBestStudents(students);
        sb.append(bestStudents.size() > 1 ? "Best students:\n" : "Best student:\n");
        for (var student : bestStudents) {
            sb.append("%s (avg grade - %.2f)\n".formatted(student.getName(), student.getAvgGrade()));
        }
        sb.append("\n");

        var worstStudents = calcWorstStudents(students);
        sb.append(worstStudents.size() > 1 ? "Worst students:\n" : "Worst student:\n");
        for (var student : worstStudents) {
            sb.append("%s (avg grade - %.2f)\n".formatted(student.getName(), student.getAvgGrade()));
        }
        sb.append("\n");

        sb.append("Number of students: %d\n".formatted(students.size()));

        return sb.toString();
    }

    private static Map<String, Double> calcAvgGrades(List<Student> students) {
        var totals = new HashMap<String, Double>();
        var counts = new HashMap<String, Integer>();

        for (Student s : students) {
            for (var entry : s.getGrades().entrySet()) {
                String subject = entry.getKey();
                int grade = entry.getValue();
                totals.put(subject, totals.getOrDefault(subject, 0.0) + grade);
                counts.put(subject, counts.getOrDefault(subject, 0) + 1);
            }
        }

        var avgGrades = new HashMap<String, Double>();

        for (String subject : totals.keySet()) {
            double avg = totals.get(subject) / counts.get(subject);
            avgGrades.put(subject, avg);
        }

        return avgGrades;
    }

    private static List<Student> calcBestStudents(List<Student> students) {
        double maxAvg = students.stream().mapToDouble(Student::getAvgGrade).max().orElse(0.0);
        return students.stream()
                .filter(student -> Math.abs(student.getAvgGrade() - maxAvg) < EPSILON)
                .toList();
    }

    private static List<Student> calcWorstStudents(List<Student> students) {
        double minAvg = students.stream().mapToDouble(Student::getAvgGrade).min().orElse(0.0);
        return students.stream()
                .filter(student -> Math.abs(student.getAvgGrade() - minAvg) < EPSILON)
                .toList();
    }

    public static void save(String report, String directory) {
        try {
            Path path = Paths.get(directory, REPORT_FILE_NAME);
            Files.writeString(path, report);
        } catch (IOException e) {
            throw new RuntimeException("Error: cannot save report to file", e);
        }
    }
}
