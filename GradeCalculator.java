import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based Grade Calculator
 * - Modular methods
 * - Input validation & error handling
 * - Decision making and loops
 *
 * To run: compile and run this single file (javac GradeCalculator.java && java GradeCalculator)
 */
public class GradeCalculator {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Console Grade Calculator ===");

        int numStudents = getValidatedInt("Enter number of students:", 1, 500);
        int numSubjects = getValidatedInt("Enter number of subjects per student:", 1, 50);

        List<Student> students = new ArrayList<>();

        for (int i = 0; i < numStudents; i++) {
            System.out.printf("%n--- Enter data for Student %d --- %n", i + 1);
            String name = getNonEmptyString("Student name:");

            double[] marks = new double[numSubjects];
            for (int s = 0; s < numSubjects; s++) {
                String prompt = String.format("Marks for Subject %d (0-100):", s + 1);
                marks[s] = getValidatedDouble(prompt, 0.0, 100.0);
            }

            Student st = new Student(name, marks);
            st.calculate(); // compute totals/averages/grade
            students.add(st);
        }

        printAllReports(students);
        printClassSummary(students);

        System.out.println("\nThank you for using Grade Calculator. Goodbye!");
    }

    // ----------------------- Input & Validation Helpers -----------------------

    private static int getValidatedInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " ");
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value < min || value > max) {
                    System.out.printf("Please enter an integer between %d and %d.%n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Try again.");
            }
        }
    }

    private static double getValidatedDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt + " ");
            try {
                String line = scanner.nextLine().trim();
                double value = Double.parseDouble(line);
                if (value < min || value > max) {
                    System.out.printf("Please enter a number between %.2f and %.2f.%n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private static String getNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = scanner.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println("Input cannot be empty. Try again.");
                continue;
            }
            return s;
        }
    }

    // ----------------------- Reporting & Summary -----------------------

    private static void printAllReports(List<Student> students) {
        System.out.println("\n=== Individual Student Reports ===");
        for (Student s : students) {
            System.out.println(s.getReport());
        }
    }

    private static void printClassSummary(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students to summarize.");
            return;
        }
        double sumPercent = 0.0;
        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;
        Student bestStudent = null;
        Student worstStudent = null;
        int passCount = 0;

        for (Student s : students) {
            sumPercent += s.percentage;
            if (s.percentage > highest) {
                highest = s.percentage;
                bestStudent = s;
            }
            if (s.percentage < lowest) {
                lowest = s.percentage;
                worstStudent = s;
            }
            if (s.isPass) passCount++;
        }

        double classAvg = sumPercent / students.size();

        System.out.println("\n=== Class Summary ===");
        System.out.printf("Number of students: %d%n", students.size());
        System.out.printf("Class Average Percentage: %.2f%%%n", classAvg);
        System.out.printf("Highest Percentage: %.2f%% (Student: %s)%n", highest, bestStudent != null ? bestStudent.name : "N/A");
        System.out.printf("Lowest Percentage: %.2f%% (Student: %s)%n", lowest, worstStudent != null ? worstStudent.name : "N/A");
        System.out.printf("Pass Count: %d / %d%n", passCount, students.size());
        System.out.printf("Pass Percentage: %.2f%%%n", (passCount * 100.0) / students.size());
    }

    // ----------------------- Student class & grading logic -----------------------

    private static class Student {
        String name;
        double[] marks;
        double total;
        double average;
        double percentage;
        String grade;
        boolean isPass;

        Student(String name, double[] marks) {
            this.name = name;
            this.marks = marks.clone();
        }

        void calculate() {
            total = 0.0;
            for (double m : marks) total += m;
            average = total / marks.length;                     // average marks per subject
            percentage = (total / (marks.length * 100.0)) * 100.0; // percent of full marks
            grade = getGradeFromPercentage(percentage);
            isPass = checkPass(marks);
        }

        private boolean checkPass(double[] marks) {
            // define pass as 40% in each subject and overall >= 40
            for (double m : marks) {
                if (m < 40.0) return false;
            }
            return percentage >= 40.0;
        }

        private String getGradeFromPercentage(double pct) {
            // Decision-making: grade bands
            if (pct >= 90.0) return "A+";
            if (pct >= 80.0) return "A";
            if (pct >= 70.0) return "B";
            if (pct >= 60.0) return "C";
            if (pct >= 50.0) return "D";
            return "F";
        }

        String getReport() {
            StringBuilder sb = new StringBuilder();
            sb.append("\n-----------------------------\n");
            sb.append("Student: ").append(name).append("\n");
            for (int i = 0; i < marks.length; i++) {
                sb.append(String.format("Subject %d: %.2f%n", i + 1, marks[i]));
            }
            sb.append(String.format("Total: %.2f%n", total));
            sb.append(String.format("Average (per subject): %.2f%n", average));
            sb.append(String.format("Percentage: %.2f%%%n", percentage));
            sb.append(String.format("Grade: %s%n", grade));
            sb.append(String.format("Result: %s%n", isPass ? "PASS" : "FAIL"));
            sb.append("-----------------------------");
            return sb.toString();
        }
    }
}

