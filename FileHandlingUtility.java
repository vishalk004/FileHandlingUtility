import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.nio.file.attribute.BasicFileAttributes;

/**
 * FileHandlingUtility
 *
 * Simple interactive console utility to demonstrate file handling:
 * create, read, write (overwrite), append, search, replace, rename,
 * delete, copy, move, show metadata.
 *
 * Compile:
 *   javac FileHandlingUtility.java
 * Run:
 *   java FileHandlingUtility
 *
 * Author: Vishal Vabhanagiri
 * Date: 2025
 */
public class FileHandlingUtility {

    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

    public static void main(String[] args) {
        System.out.println("==== File Handling Utility ====");
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": createFile(); break;
                    case "2": writeFile(false); break;      // overwrite
                    case "3": writeFile(true); break;       // append
                    case "4": readFile(); break;
                    case "5": searchInFile(); break;
                    case "6": replaceInFile(); break;
                    case "7": renameFile(); break;
                    case "8": deleteFile(); break;
                    case "9": copyFile(); break;
                    case "10": moveFile(); break;
                    case "11": showMetadata(); break;
                    case "0":
                        System.out.println("Exiting. Goodbye!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid option. Enter number from menu.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
            System.out.println(); // blank line between operations
        }
    }

    private static void printMenu() {
        System.out.println("\nChoose an operation:");
        System.out.println("1  - Create a new file");
        System.out.println("2  - Overwrite file (write)");
        System.out.println("3  - Append to file");
        System.out.println("4  - Read/display file");
        System.out.println("5  - Search text in file");
        System.out.println("6  - Replace text in file");
        System.out.println("7  - Rename file");
        System.out.println("8  - Delete file");
        System.out.println("9  - Copy file");
        System.out.println("10 - Move (cut) file");
        System.out.println("11 - Show file metadata");
        System.out.println("0  - Exit");
        System.out.print("Enter option: ");
    }

    private static Path promptPath(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return Paths.get(input);
    }

    private static void createFile() throws IOException {
        Path path = promptPath("Enter path of file to create (e.g., data/example.txt): ");
        if (Files.exists(path)) {
            System.out.println("File already exists: " + path.toString());
            return;
        }
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        Files.createFile(path);
        System.out.println("Created file: " + path.toString());
    }

    private static void writeFile(boolean append) throws IOException {
        Path path = promptPath("Enter path of file to " + (append ? "append to" : "overwrite") + ": ");
        if (!Files.exists(path)) {
            System.out.println("File does not exist. A new file will be created.");
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            Files.createFile(path);
        }
        System.out.println("Enter text lines. Type a single line with only ':wq' to finish:");
        List<String> lines = new ArrayList<>();
        while (true) {
            String line = scanner.nextLine();
            if (line.equals(":wq")) break;
            lines.add(line);
        }
        if (append) {
            Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            System.out.println("Appended to " + path.toString());
        } else {
            Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("Wrote (overwritten) " + path.toString());
        }
    }

    private static void readFile() throws IOException {
        Path path = promptPath("Enter path of file to read: ");
        if (!Files.exists(path)) {
            System.out.println("File not found: " + path.toString());
            return;
        }
        System.out.println("---- File contents (" + path.toString() + ") ----");
        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int ln = 1;
            while ((line = br.readLine()) != null) {
                System.out.printf("%4d: %s%n", ln++, line);
            }
        }
        System.out.println("---- End of file ----");
    }

    private static void searchInFile() throws IOException {
        Path path = promptPath("Enter path of file to search in: ");
        if (!Files.exists(path)) {
            System.out.println("File not found.");
            return;
        }
        System.out.print("Enter search string (case-sensitive): ");
        String query = scanner.nextLine();
        boolean found = false;
        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int ln = 1;
            while ((line = br.readLine()) != null) {
                if (line.contains(query)) {
                    System.out.printf("Found at line %d: %s%n", ln, line);
                    found = true;
                }
                ln++;
            }
        }
        if (!found) System.out.println("No occurrences found.");
    }

    private static void replaceInFile() throws IOException {
        Path path = promptPath("Enter path of file to perform search-and-replace: ");
        if (!Files.exists(path)) {
            System.out.println("File not found.");
            return;
        }
        System.out.print("Enter search string (case-sensitive): ");
        String search = scanner.nextLine();
        System.out.print("Enter replacement string: ");
        String replacement = scanner.nextLine();

        // Read all content
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        boolean any = false;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(search)) {
                lines.set(i, lines.get(i).replace(search, replacement));
                any = true;
            }
        }
        if (!any) {
            System.out.println("No occurrences found. No changes made.");
            return;
        }
        // Write back (atomic write recommended for production; here simple overwrite)
        Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        System.out.println("Replacements done and file updated.");
    }

    private static void renameFile() throws IOException {
        Path source = promptPath("Enter current path of the file: ");
        if (!Files.exists(source)) {
            System.out.println("Source file does not exist.");
            return;
        }
        Path target = promptPath("Enter new path/name for the file: ");
        Path parent = target.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Renamed/moved file to: " + target.toString());
    }

    private static void deleteFile() throws IOException {
        Path path = promptPath("Enter path of file to delete: ");
        if (!Files.exists(path)) {
            System.out.println("File not found.");
            return;
        }
        System.out.print("Are you sure you want to delete " + path + "? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("yes") || confirm.equals("y")) {
            Files.delete(path);
            System.out.println("Deleted: " + path.toString());
        } else {
            System.out.println("Delete canceled.");
        }
    }

    private static void copyFile() throws IOException {
        Path source = promptPath("Enter path of source file to copy: ");
        if (!Files.exists(source)) {
            System.out.println("Source file does not exist.");
            return;
        }
        Path dest = promptPath("Enter destination path (file): ");
        Path parent = dest.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Copied to: " + dest.toString());
    }

    private static void moveFile() throws IOException {
        Path source = promptPath("Enter path of source file to move: ");
        if (!Files.exists(source)) {
            System.out.println("Source file does not exist.");
            return;
        }
        Path dest = promptPath("Enter destination path (file): ");
        Path parent = dest.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        Files.move(source, dest, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Moved to: " + dest.toString());
    }

    private static void showMetadata() throws IOException {
        Path path = promptPath("Enter path of file to show metadata: ");
        if (!Files.exists(path)) {
            System.out.println("File not found.");
            return;
        }
        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
        System.out.println("File: " + path.toString());
        System.out.println("Size: " + attrs.size() + " bytes");
        System.out.println("Creation time: " + attrs.creationTime());
        System.out.println("Last modified: " + attrs.lastModifiedTime());
        System.out.println("Is directory: " + attrs.isDirectory());
        System.out.println("Is regular file: " + attrs.isRegularFile());
    }
}
