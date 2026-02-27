package com.example.fileio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser {
    public static final int MIN_FILES_NUMBER = 5;
    public static final int MIN_SUBJECTS_NUMBER = 5;
    public static final int GRADE_RANGE_FROM = 1;
    public static final int GRADE_RANGE_TO = 5;
    public static final String DELIMITER = "-";

    public static List<Student> getStudents(String directory) {
        Path dir = getDirPath(directory);
        List<Path> files = getFiles(dir);
        List<Student> students = parseFiles(files);
        return students;
    }

    private static List<Student> parseFiles(List<Path> files) {
        List<Student> students = new ArrayList<>();

        for (var path : files) {
            Student student = parseFile(path);
            students.add(student);
        }

        if (students.size() < MIN_FILES_NUMBER) {
            throw new IllegalArgumentException("Error: too little number of files, min " + MIN_FILES_NUMBER);
        }

        return students;
    }

    private static Student parseFile(Path path) {
        String filename = path.getFileName().toString();
        String studentName = filename.replace(".txt", "");

        Student student = new Student(studentName);

        try (var lines = Files.lines(path)) {
            lines.forEach(line -> parseLine(line, filename, student));
        } catch (IOException e) {
            throw new RuntimeException("Error: cannot read from file '" + filename + "'", e);
        }

        if (student.getSubjects().size() < MIN_SUBJECTS_NUMBER) {
            throw new IllegalArgumentException(wrongFormat(
                    "too little number of subjects, min " + MIN_SUBJECTS_NUMBER, filename));
        }

        return student;
    }

    private static void parseLine(String line, String filename, Student student) {
        if (line.trim().isEmpty()) {
            return;
        }

        String[] parts = line.split(DELIMITER);

        if (parts.length != 2) {
            throw new IllegalArgumentException(wrongFormat("only one '" + DELIMITER + "' allowed", filename, line));
        }

        String subject = parts[0].trim();
        int grade;

        try {
            grade = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(wrongFormat("integer number expected", filename, line), e);
        }

        if (grade < GRADE_RANGE_FROM || grade > GRADE_RANGE_TO) {
            throw new IllegalArgumentException(wrongFormat(
                    "grade must be from " + GRADE_RANGE_FROM + " to " + GRADE_RANGE_TO, filename, line));
        }

        student.setGrade(subject, grade);
    }

    private static Path getDirPath(String directory) {
        Path dir = Path.of(directory);

        if (Files.notExists(dir)) {
            throw new IllegalArgumentException("Error: Path does not exist");
        }

        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("Error: Path is not a directory");
        }

        return dir;
    }

    private static List<Path> getFiles(Path dir) {
        List<Path> files = new ArrayList<>();

        try (var stream = Files.list(dir)) {
            stream.filter(Files::isRegularFile)
                    .forEach(path -> {
                        String filename = path.getFileName().toString();
                        if (filename.matches("^\\S+ \\S+ \\S+\\.txt$")) {
                            files.add(path);
                        } else {
                            System.err.println(wrongFormat("filename is incorrect and it will be skipped", filename));
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException("Error: cannot read files in directory: " + dir, e);
        }

        return files;
    }

    private static String wrongFormat(String message, String filename) {
        return "Error: Wrong format (" + message + ") in file '" + filename + "'";
    }

    private static String wrongFormat(String message, String filename, String line) {
        return wrongFormat(message, filename) + " in line: " + line;
    }
}
