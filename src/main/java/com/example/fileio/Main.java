package com.example.fileio;

import java.util.List;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        String directory = getDirectory();
        List<Student> students = Parser.getStudents(directory);

        String report = Report.create(students);
        Report.save(report, directory);

        System.out.println(report);
    }

    private static String getDirectory() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Input path to directory with students grades files: ");
        String directory = scanner.nextLine().trim();

        return directory;
    }
}