import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import javax.swing.JFrame;

// ================== Utility for Colored Text ==================
class ConsoleColor {
    public static final String RESET = "\033[0m";
    public static final String RED = "\033[31m";
    public static final String GREEN = "\033[32m";
    public static final String YELLOW = "\033[33m";
    public static final String BLUE = "\033[34m";
    public static final String CYAN = "\033[36m";
}

// ================== Book Class ==================
class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    String barcode, title, author;
    int totalCopies, availableCopies;

    public Book(String barcode, String title, String author, int totalCopies) {
        this.barcode = barcode;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    @Override
    public String toString() {
        return String.format("Barcode: %s | Title: %s | Author: %s | Available: %d/%d",
                barcode, title, author, availableCopies, totalCopies);
    }
}

// ================== BorrowedBook Class ==================
class BorrowedBook implements Serializable {
    private static final long serialVersionUID = 1L;
    String barcode, title;
    LocalDate borrowedDate, returnDate;
    double penalty;

    public BorrowedBook(String barcode, String title, LocalDate borrowedDate, LocalDate returnDate) {
        this.barcode = barcode;
        this.title = title;
        this.borrowedDate = borrowedDate;
        this.returnDate = returnDate;
        this.penalty = 0;
    }

    public void updatePenalty() {
        long daysLate = ChronoUnit.DAYS.between(returnDate, LocalDate.now());
        penalty = (daysLate > 0) ? daysLate * 10 : 0; // ₱10 per day
    }
}

// ================== Borrower Class ==================
class Borrower implements Serializable {
    private static final long serialVersionUID = 1L;
    String name, contact;
    List<BorrowedBook> borrowedBooks = new ArrayList<>();

    public Borrower(String name, String contact) {
        this.name = name;
        this.contact = contact;
    }

    public void addBook(BorrowedBook book) {
        borrowedBooks.add(book);
    }

    public void removeBook(String barcode) {
        borrowedBooks.removeIf(b -> b.barcode.equals(barcode));
    }

    public boolean hasNoBooks() {
        return borrowedBooks.isEmpty();
    }

    public void updatePenalties() {
        for (BorrowedBook b : borrowedBooks) b.updatePenalty();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(ConsoleColor.CYAN + "Borrower: " + name + ConsoleColor.RESET +
                " | Contact: " + contact + "\n");
        for (BorrowedBook b : borrowedBooks) {
            sb.append("  → ").append(b.title)
              .append(" | Due: ").append(b.returnDate)
              .append(" | Penalty: ₱").append(b.penalty).append("\n");
        }
        return sb.toString();
    }
}

// ================== MAIN SYSTEM ==================
public class LibraryManagementSystem {
    private static final String LIBRARIAN_FILE = "librarians.txt";
    private static final String BOOK_FILE = "books.txt";
    private static final String BORROWER_FILE = "borrowers.txt";

    private static List<Book> books = new ArrayList<>();
    private static List<Borrower> borrowers = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadData();
        mainMenu();
    }

    // ================== MENUS ==================
    private static void mainMenu() {
        while (true) {
            System.out.println(ConsoleColor.CYAN + "\n===== Library Management System =====" + ConsoleColor.RESET);
            System.out.println("1. Register Librarian");
            System.out.println("2. Login Librarian");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> registerLibrarian();
                case "2" -> {
                    if (loginLibrarian()) librarianMenu();
                }
                case "3" -> {
                    saveData();
                    System.out.println(ConsoleColor.YELLOW + "Exiting system..." + ConsoleColor.RESET);
                    return;
                }
                default -> System.out.println(ConsoleColor.RED + "Invalid choice!" + ConsoleColor.RESET);
            }
        }
    }

    private static void librarianMenu() {
        while (true) {
            System.out.println(ConsoleColor.CYAN + "\n===== Librarian Menu =====" + ConsoleColor.RESET);
            System.out.println("1. Manage Books");
            System.out.println("2. Manage Borrowers");
            System.out.println("3. View Reports");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> manageBooksMenu();
                case "2" -> manageBorrowersMenu();
                case "3" -> viewReports();
                case "4" -> {
                    saveData();
                    return;
                }
                default -> System.out.println(ConsoleColor.RED + "Invalid choice!" + ConsoleColor.RESET);
            }
        }
    }

    private static void manageBooksMenu() {
        while (true) {
            System.out.println(ConsoleColor.CYAN + "\n--- Manage Books ---" + ConsoleColor.RESET);
            System.out.println("1. Add Book");
            System.out.println("2. Remove Book");
            System.out.println("3. View All Books");
            System.out.println("4. Back");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> addBook();
                case "2" -> removeBook();
                case "3" -> viewBooks();
                case "4" -> { return; }
                default -> System.out.println(ConsoleColor.RED + "Invalid choice!" + ConsoleColor.RESET);
            }
        }
    }

    private static void manageBorrowersMenu() {
        while (true) {
            System.out.println(ConsoleColor.CYAN + "\n--- Manage Borrowers ---" + ConsoleColor.RESET);
            System.out.println("1. Borrow Book");
            System.out.println("2. Return Book");
            System.out.println("3. Extend Borrow Period");
            System.out.println("4. View Borrowers");
            System.out.println("5. Back");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> borrowBook();
                case "2" -> returnBook();
                case "3" -> extendBorrow();
                case "4" -> viewBorrowers();
                case "5" -> { return; }
                default -> System.out.println(ConsoleColor.RED + "Invalid choice!" + ConsoleColor.RESET);
            }
        }
    }

    // ================== LIBRARIAN ==================
    private static void registerLibrarian() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LIBRARIAN_FILE, true))) {
            bw.write(username + "," + password);
            bw.newLine();
            System.out.println(ConsoleColor.GREEN + "Librarian registered successfully!" + ConsoleColor.RESET);
        } catch (IOException e) {
            System.out.println(ConsoleColor.RED + "Error saving librarian." + ConsoleColor.RESET);
        }
    }

    private static boolean loginLibrarian() {
        System.out.print("Enter username: ");
        String user = scanner.nextLine();
        System.out.print("Enter password: ");
        String pass = scanner.nextLine();

        try (BufferedReader br = new BufferedReader(new FileReader(LIBRARIAN_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data[0].equals(user) && data[1].equals(pass)) {
                    System.out.println(ConsoleColor.GREEN + "Login successful!" + ConsoleColor.RESET);
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println(ConsoleColor.RED + "Error reading librarian file." + ConsoleColor.RESET);
        }
        System.out.println(ConsoleColor.RED + "Invalid credentials." + ConsoleColor.RESET);
        return false;
    }

    // ================== BOOK MANAGEMENT ==================
    private static void addBook() {
        System.out.print("Enter barcode: ");
        String barcode = scanner.nextLine();
        System.out.print("Enter title: ");
        String title = scanner.nextLine();
        System.out.print("Enter author: ");
        String author = scanner.nextLine();
        System.out.print("Enter number of copies: ");
        int copies = Integer.parseInt(scanner.nextLine());

        books.add(new Book(barcode, title, author, copies));
        saveData();
        System.out.println(ConsoleColor.GREEN + "Book added successfully!" + ConsoleColor.RESET);
    }

    private static void removeBook() {
        System.out.print("Enter book barcode to remove: ");
        String barcode = scanner.nextLine();
        boolean removed = books.removeIf(b -> b.barcode.equals(barcode));
        if (removed) {
            saveData();
            System.out.println(ConsoleColor.GREEN + "Book removed successfully!" + ConsoleColor.RESET);
        } else {
            System.out.println(ConsoleColor.RED + "Book not found!" + ConsoleColor.RESET);
        }
    }

    private static void viewBooks() {
        if (books.isEmpty()) {
            System.out.println(ConsoleColor.YELLOW + "No books available." + ConsoleColor.RESET);
            return;
        }
        System.out.println(ConsoleColor.CYAN + "\n--- Book List ---" + ConsoleColor.RESET);
        books.forEach(b -> System.out.println(b));
    }

    // ================== BORROWER MANAGEMENT ==================
    static void borrowBook() {
        System.out.println(ConsoleColor.CYAN + "\n=== Borrow a Book ===" + ConsoleColor.RESET);
        System.out.print("Enter borrower name: ");
        String borrowerName = scanner.nextLine();
    
        Borrower borrower = null;
        for (Borrower b : borrowers) {
            if (b.name.equalsIgnoreCase(borrowerName)) {
                borrower = b;
                System.out.println(ConsoleColor.BLUE + "Welcome back, " + borrowerName + "! Your contact info has been loaded." + ConsoleColor.RESET);
                break;
            }
        }
    
        // If borrower not found, ask for contact info and register as new
        if (borrower == null) {
            System.out.print("Enter contact (email or phone number): ");
            String contact = scanner.nextLine();
            borrower = new Borrower(borrowerName, contact);
            borrowers.add(borrower);
            System.out.println(ConsoleColor.GREEN + "New borrower registered successfully!" + ConsoleColor.RESET);
        }
    
        System.out.print("Scan book barcode: ");
        String bc = scanner.nextLine();
    
        Book found = null;
        for (Book b : books) {
            if (b.barcode.equals(bc)) {
                found = b;
                break;
            }
        }
    
        if (found == null) {
            System.out.println(ConsoleColor.RED + "Book not found in system." + ConsoleColor.RESET);
            return;
        }
    
        if (found.availableCopies <= 0) {
            System.out.println(ConsoleColor.YELLOW + "Sorry, all copies of this book are currently borrowed." + ConsoleColor.RESET);
            return;
        }
    
        System.out.print("How many days will you borrow it? (Max 3 days): ");
        int days;
        try {
            days = Integer.parseInt(scanner.nextLine());
            if (days > 3) {
                System.out.println(ConsoleColor.RED + "You can only borrow for 1 to 3 days maximum." + ConsoleColor.RESET);
                return;
            }
        } catch (Exception e) {
            System.out.println(ConsoleColor.RED + "Invalid input. Borrowing cancelled." + ConsoleColor.RESET);
            return;
        }

    
        // Reduce available copies
        found.availableCopies--;
    
        // Add borrow record to borrower
        LocalDate borrowedDate = LocalDate.now();
        LocalDate returnDate = borrowedDate.plusDays(days);
        borrower.addBook(new BorrowedBook(found.barcode, found.title, borrowedDate, returnDate));
        generateReceipt(borrower, new BorrowedBook(found.barcode, found.title, borrowedDate, returnDate));

    
        System.out.println(ConsoleColor.GREEN + "Book borrowed successfully!" + ConsoleColor.RESET);
    
        saveData();
    }        

    private static void returnBook() {
        System.out.print("Enter borrower name: ");
        String name = scanner.nextLine();
        System.out.print("Enter book barcode to return: ");
        String barcode = scanner.nextLine();

        Borrower borrower = borrowers.stream().filter(b -> b.name.equalsIgnoreCase(name)).findFirst().orElse(null);
        if (borrower == null) {
            System.out.println(ConsoleColor.RED + "Borrower not found!" + ConsoleColor.RESET);
            return;
        }

        BorrowedBook borrowedBook = borrower.borrowedBooks.stream()
            .filter(b -> b.barcode.equals(barcode))
            .findFirst()
            .orElse(null);

        if (borrowedBook == null) {
            System.out.println(ConsoleColor.RED + "This borrower did not borrow that book!" + ConsoleColor.RESET);
            return;
        }

        // --- Check for overdue ---
        long daysLate = ChronoUnit.DAYS.between(borrowedBook.returnDate, LocalDate.now());
        if (daysLate > 0) {
            double penalty = daysLate * 10; // ₱10 per day
            System.out.println(ConsoleColor.YELLOW + "⚠ This book is overdue by " + daysLate + " day(s)." + ConsoleColor.RESET);
            System.out.println(ConsoleColor.RED + "Total penalty: ₱" + penalty + ConsoleColor.RESET);
            System.out.print(ConsoleColor.CYAN + "Has the borrower paid the penalty? (yes/no): " + ConsoleColor.RESET);
            String paid = scanner.nextLine().trim().toLowerCase();

            if (!paid.equals("yes")) {
                System.out.println(ConsoleColor.RED + "Return cancelled. Borrower must pay penalty first." + ConsoleColor.RESET);
                return; // stop process
            } else {
                System.out.println(ConsoleColor.GREEN + "Penalty confirmed as paid. Proceeding with return..." + ConsoleColor.RESET);
            }
        } else {
            System.out.println(ConsoleColor.GREEN + "Returned on time — no penalties." + ConsoleColor.RESET);
        }

        // --- Proceed with actual return ---
        borrower.removeBook(barcode);
        books.stream().filter(b -> b.barcode.equals(barcode)).findFirst().ifPresent(b -> b.availableCopies++);

        if (borrower.hasNoBooks()) borrowers.remove(borrower);

        saveData();
        System.out.println(ConsoleColor.GREEN + "Book returned successfully!" + ConsoleColor.RESET);

    }

    private static void extendBorrow() {
        System.out.print("Enter borrower name: ");
        String name = scanner.nextLine();

        Borrower borrower = borrowers.stream().filter(b -> b.name.equalsIgnoreCase(name)).findFirst().orElse(null);
        if (borrower == null) {
            System.out.println(ConsoleColor.RED + "Borrower not found!" + ConsoleColor.RESET);
            return;
        }

        System.out.print("Enter barcode of the book to extend: ");
        String barcode = scanner.nextLine();
        BorrowedBook borrowed = borrower.borrowedBooks.stream().filter(b -> b.barcode.equals(barcode)).findFirst().orElse(null);
        if (borrowed == null) {
            System.out.println(ConsoleColor.RED + "Book not found in borrower's list!" + ConsoleColor.RESET);
            return;
        }

        System.out.print("Enter number of extra days to extend: ");
        int extra = Integer.parseInt(scanner.nextLine());

        // Calculate total days after extension
        long totalDays = ChronoUnit.DAYS.between(borrowed.borrowedDate, borrowed.returnDate.plusDays(extra));

        if (totalDays > 3) {
            System.out.println(ConsoleColor.RED + 
                "Extension denied. The total borrow period cannot exceed 3 days." + ConsoleColor.RESET);
            return;
        }

// Proceed if within limit
borrowed.returnDate = borrowed.returnDate.plusDays(extra);
saveData();
System.out.println(ConsoleColor.GREEN + "Borrow period extended successfully!" + ConsoleColor.RESET);
    }

    private static void viewBorrowers() {
        if (borrowers.isEmpty()) {
            System.out.println(ConsoleColor.YELLOW + "No active borrowers." + ConsoleColor.RESET);
            return;
        }

        System.out.println(ConsoleColor.CYAN + "\n--- Borrowers List ---" + ConsoleColor.RESET);
        for (Borrower b : borrowers) {
            b.updatePenalties();
            System.out.println(b);
        }
    }

    // ================== REPORTS ==================
    private static void viewReports() {
        System.out.println(ConsoleColor.CYAN + "\n--- Due Date Reminders ---" + ConsoleColor.RESET);
        for (Borrower b : borrowers) {
            for (BorrowedBook bb : b.borrowedBooks) {
                long daysLate = ChronoUnit.DAYS.between(bb.returnDate, LocalDate.now());
                if (daysLate > 0) {
                    System.out.println(ConsoleColor.YELLOW + 
                        "Reminder sent to " + b.name + " (" + b.contact + "): " +
                        bb.title + " is overdue by " + daysLate + " day(s)." + ConsoleColor.RESET);
                }
            }
        }
    }

    // ================== FILE STORAGE ==================
    @SuppressWarnings("unchecked")
    static void loadData() {
        books = loadObject(BOOK_FILE, new ArrayList<>());
        borrowers = loadObject(BORROWER_FILE, new ArrayList<>());
    }

    static void saveData() {
        saveObject(BOOK_FILE, books);
        saveObject(BORROWER_FILE, borrowers);
    }

    private static void generateReceipt(Borrower borrower, BorrowedBook borrowedBook) {
        String fileName = borrower.name.replaceAll("\s+", "_") + "_receipt.txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName, true))) {
            writer.println("===== Library Borrow Receipt =====");
            writer.println("Date Issued: " + LocalDate.now());
            writer.println("-----------------------------------");
            writer.println("Borrower: " + borrower.name);
            writer.println("Contact: " + borrower.contact);
            writer.println("Book Title: " + borrowedBook.title);
            writer.println("Barcode: " + borrowedBook.barcode);
            writer.println("Borrow Date: " + borrowedBook.borrowedDate);
            writer.println("Return Date: " + borrowedBook.returnDate);
            writer.println("-----------------------------------");
            writer.println("Note: ₱10/day penalty applies after the due date.");
            writer.println("Thank you for borrowing!");
            writer.println("===================================\n");
            System.out.println(ConsoleColor.GREEN + 
                "Receipt generated: " + fileName + ConsoleColor.RESET);
        } catch (IOException e) {
            System.out.println(ConsoleColor.RED + 
                "Error generating receipt: " + e.getMessage() + ConsoleColor.RESET);
        }
    }
    

    private static <T> T loadObject(String file, T defaultValue) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (T) ois.readObject();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private static void saveObject(String file, Object data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.out.println(ConsoleColor.RED + "Error saving data: " + e.getMessage() + ConsoleColor.RESET);
        }
    }

    public boolean loginLibrarianGUI(String user, String pass) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'loginLibrarianGUI'");
    }

    public void addBookGUI(String text, String text2, String text3, int int1) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addBookGUI'");
    }

    public String getBooksString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getBooksString'");
    }

    public boolean removeBookGUI(JFrame frame) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'removeBookGUI'");
    }

    public Object borrowBookGUI(JFrame frame) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'borrowBookGUI'");
    }

    public Object extendBorrowGUI(JFrame frame) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'extendBorrowGUI'");
    }
}
