package Lessons;

public class Student {
    private String name;
    private double grade;

    public Student(String name, double grade) {
        this.name = name.trim();
        this.grade = grade;
    }

    public String getName() {
        return name;
    }

    public double getGrade() {
        return grade;
    }

    public void setGrade(double grade) {
        this.grade = grade;
    }

    @Override
    public String toString() {
        return name + " - " + grade;
    }
}
