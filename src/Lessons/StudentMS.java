package Lessons;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class StudentMS {
    private static final List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> addStudent(sc);
                case "2" -> updateGrade(sc);
                case "3" -> listStudents();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }

        sc.close();
        System.out.println("Exiting StudentMS.");
    }

    private static void printMenu() {
        System.out.println("\nStudent Management System");
        System.out.println("1. Add student");
        System.out.println("2. Update grade");
        System.out.println("3. List students");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private static void addStudent(Scanner sc) {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        if (findByName(name).isPresent()) {
            System.out.println("Student already exists.");
            return;
        }
        System.out.print("Grade (numeric): ");
        String g = sc.nextLine().trim();
        try {
            double grade = Double.parseDouble(g);
            students.add(new Student(name, grade));
            System.out.println("Added: " + name);
        } catch (NumberFormatException e) {
            System.out.println("Invalid grade.");
        }
    }

    private static void updateGrade(Scanner sc) {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        Optional<Student> opt = findByName(name);
        if (opt.isEmpty()) {
            System.out.println("Student not found.");
            return;
        }
        System.out.print("New grade (numeric): ");
        String g = sc.nextLine().trim();
        try {
            double grade = Double.parseDouble(g);
            opt.get().setGrade(grade);
            System.out.println("Updated: " + name + " -> " + grade);
        } catch (NumberFormatException e) {
            System.out.println("Invalid grade.");
        }
    }

    private static void listStudents() {
        if (students.isEmpty()) {
            System.out.println("No students.");
            return;
        }
        System.out.println("Students:");
        for (Student s : students) {
            System.out.println(" - " + s);
        }
    }

    private static Optional<Student> findByName(String name) {
        return students.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }
}
