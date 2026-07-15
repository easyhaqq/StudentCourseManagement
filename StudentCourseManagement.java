import java.io.*;
import java.util.*;

/**
 * Course Class: Represents a single course entity.
 * Demonstrates proper use of classes and objects.
 */
class Course {
    private String code;
    private String title;
    private int unit;

    public Course(String code, String title, int unit) {
        // String processing: trimming and casing 
        this.code = code.trim().toUpperCase(); 
        this.title = title.trim();
        this.unit = unit;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getUnit() { return unit; }

    @Override
    public String toString() {
        return String.format("Code: %-8s | Title: %-30s | Units: %d", code, title, unit);
    }

    // Formating the object data for file saving
    public String toFileString() {
        return code + "," + title + "," + unit;
    }
}

/**
 * Main Application Class: This part handles logical decision-making, looping, and I/O.
 */
public class StudentCourseManagement {
    private static final String FILE_NAME = "courses.txt";
    private List<Course> courses = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        StudentCourseManagement system = new StudentCourseManagement();
        system.run();
    }

    /**
     * Main menu loop[cite: 28, 34].
     */
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Student Course Management System ===");
            System.out.println("1. Add Course");
            System.out.println("2. View All Courses");
            System.out.println("3. Search Course by Code");
            System.out.println("4. Compute Total Units");
            System.out.println("5. Save to File");
            System.out.println("6. Load from File");
            System.out.println("7. Exit Program");
            System.out.print("Select an option (1-7): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1: addCourse(); break;
                    case 2: viewAllCourses(); break;
                    case 3: searchCourse(); break;
                    case 4: 
                        // Used a recursive method to calculate total units 
                        int total = computeTotalUnitsRecursive(courses, 0);
                        System.out.println("\n>>> Total Credit Units: " + total);
                        break;
                    case 5: saveToFile(); break;
                    case 6: loadFromFile(); break;
                    case 7:
                        running = false;
                        System.out.println("\nExiting the system. Goodbye!");
                        break;
                    default:
                        System.out.println("\n[!] Invalid option. Please select a number between 1 and 7.");
                }
            } catch (NumberFormatException e) {
                // Handling invalid menu input 
                System.out.println("\n[!] Error: Invalid input. Please enter a valid number.");
            } catch (Exception e) {
                // Handling general exceptions [cite: 36]
                System.out.println("\n[!] An unexpected error occurred: " + e.getMessage());
            }
        }
    }

    private void addCourse() {
        System.out.println("\n--- Add New Course ---");
        System.out.print("Enter Course Code (e.g., COS201): ");
        String code = scanner.nextLine();
        
        System.out.print("Enter Course Title: ");
        String title = scanner.nextLine();
        
        int unit = 0;
        boolean validUnit = false;
        while (!validUnit) {
            System.out.print("Enter Course Units: ");
            try {
                unit = Integer.parseInt(scanner.nextLine().trim());
                if(unit <= 0) {
                    System.out.println("[!] Units must be a positive integer.");
                    continue;
                }
                validUnit = true;
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid unit. Please enter a number.");
            }
        }

        courses.add(new Course(code, title, unit));
        System.out.println(">>> Course added successfully.");
    }

    private void viewAllCourses() {
        System.out.println("\n--- All Recorded Courses ---");
        if (courses.isEmpty()) {
            System.out.println("No courses recorded yet.");
            return;
        }
        for (Course c : courses) {
            System.out.println(c.toString());
        }
    }

    private void searchCourse() {
        System.out.println("\n--- Search Course ---");
        System.out.print("Enter Course Code to search: ");
        String searchCode = scanner.nextLine().trim().toUpperCase(); // String validation 
        
        boolean found = false;
        for (Course c : courses) {
            if (c.getCode().equals(searchCode)) {
                System.out.println(">>> Course Found: " + c.toString());
                found = true;
                break;
            }
        }
        
        if (!found) {
            System.out.println(">>> No course found with code: " + searchCode);
        }
    }

    /**
     * Recursive function to compute total units.
     */
    private int computeTotalUnitsRecursive(List<Course> list, int index) {
        // Base case: if we have reached the end of the list
        if (index >= list.size()) {
            return 0;
        }
        // Recursive step: current unit + sum of the rest of the list
        return list.get(index).getUnit() + computeTotalUnitsRecursive(list, index + 1);
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Course c : courses) {
                writer.write(c.toFileString());
                writer.newLine();
            }
            System.out.println("\n>>> Courses successfully saved to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("\n[!] Error saving to file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("\n[!] No saved data found. File does not exist.");
            return;
        }

        courses.clear(); // Clear current list before loading
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    courses.add(new Course(parts[0], parts[1], Integer.parseInt(parts[2])));
                }
            }
            System.out.println("\n>>> Courses successfully loaded from " + FILE_NAME);
        } catch (IOException | NumberFormatException e) {
            System.out.println("\n[!] Error loading from file: Data might be corrupted.");
        }
    }
}