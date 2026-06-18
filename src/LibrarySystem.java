import java.util.List;
import java.util.Scanner;

public class LibrarySystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DatabaseManager db = new DatabaseManager();

        try {
            // Test connection first
            db.getConnection().close();
            System.out.println("Database connected successfully!\n");
        } catch (Exception e) {
            System.err.println("Database Connection Failed! " + e.getMessage());
            System.out.println("Please check your MySQL username, password, and ensure MySQL is running.");
            return;
        }

        boolean exit = false;

        while (!exit) {
            System.out.println("===============================================");
            System.out.println("      Core Java Library Management System      ");
            System.out.println("===============================================");
            System.out.println("1. Add a Book");
            System.out.println("2. View All Books");
            System.out.println("3. Register a Member");
            System.out.println("4. View All Members");
            System.out.println("5. Issue a Book");
            System.out.println("6. Return a Book (Calculates Fine)");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.\n");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter Book Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter Author Name: ");
                    String author = scanner.nextLine();
                    System.out.print("Enter ISBN: ");
                    String isbn = scanner.nextLine();
                    System.out.print("Enter Number of Copies: ");

                    try {
                        int copies = Integer.parseInt(scanner.nextLine());
                        Book newBook = new Book(0, title, author, isbn, copies, copies);
                        db.addBook(newBook);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number!\n");
                    }
                    break;

                case 2:
                    System.out.println("\n--- List of Books ---");
                    List<Book> books = db.getAllBooks();
                    for (Book b : books) {
                        System.out.println(b.toString());
                    }
                    System.out.println("---------------------\n");
                    break;

                case 3:
                    System.out.print("Enter Member Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter Phone: ");
                    String phone = scanner.nextLine();

                    Member newMember = new Member(0, name, email, phone);
                    db.addMember(newMember);
                    break;

                case 4:
                    System.out.println("\n--- List of Members ---");
                    List<Member> members = db.getAllMembers();
                    for (Member m : members) {
                        System.out.println(m.toString());
                    }
                    System.out.println("-----------------------\n");
                    break;

                case 5:
                    try {
                        System.out.print("Enter Book ID to issue: ");
                        int issueBookId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter Member ID: ");
                        int issueMemberId = Integer.parseInt(scanner.nextLine());
                        db.issueBook(issueBookId, issueMemberId);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid numeric input!\n");
                    }
                    break;

                case 6:
                    try {
                        System.out.print("Enter Transaction ID: ");
                        int returnTxId = Integer.parseInt(scanner.nextLine());
                        db.returnBook(returnTxId);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid numeric input!\n");
                    }
                    break;

                case 0:
                    exit = true;
                    System.out.println("Exiting the system...");
                    break;

                default:
                    System.out.println("Invalid choice!\n");
            }
        }
        scanner.close();
    }
}
