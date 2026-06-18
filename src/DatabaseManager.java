import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root"; // DB Username
    private static final String PASSWORD = "root"; // DB Password

    // Encapsulate connection setup
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // CRUD: Add a Book Object
    public void addBook(Book book) {
        String query = "INSERT INTO books (title, author, isbn, total_copies, available_copies) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getIsbn());
            pstmt.setInt(4, book.getTotalCopies());
            pstmt.setInt(5, book.getAvailableCopies());
            pstmt.executeUpdate();
            System.out.println("Book added successfully!\n");
        } catch (SQLException e) {
            System.err.println("Error adding book to DB: " + e.getMessage());
        }
    }

    // CRUD: Fetch Book Objects
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String query = "SELECT * FROM books";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                books.add(new Book(
                        rs.getInt("id"), rs.getString("title"), rs.getString("author"),
                        rs.getString("isbn"), rs.getInt("total_copies"), rs.getInt("available_copies")));
            }
        } catch (SQLException e) {
            System.err.println("Error viewing books: " + e.getMessage());
        }
        return books;
    }

    // CRUD: Add a Member Object
    public void addMember(Member member) {
        String query = "INSERT INTO members (name, email, phone) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getEmail());
            pstmt.setString(3, member.getPhone());
            pstmt.executeUpdate();
            System.out.println("Member registered successfully!\n");
        } catch (SQLException e) {
            System.err.println("Error adding member: " + e.getMessage());
        }
    }

    // CRUD: Fetch Member Objects
    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String query = "SELECT * FROM members";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                members.add(new Member(
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("phone")));
            }
        } catch (SQLException e) {
            System.err.println("Error viewing members: " + e.getMessage());
        }
        return members;
    }

    // Issue Book Logic
    public void issueBook(int bookId, int memberId) {
        try (Connection conn = getConnection()) {
            String checkQuery = "SELECT available_copies FROM books WHERE id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt("available_copies") > 0) {

                    String issueQuery = "INSERT INTO transactions (book_id, member_id, issue_date) VALUES (?, ?, CURRENT_DATE)";
                    try (PreparedStatement issueStmt = conn.prepareStatement(issueQuery)) {
                        issueStmt.setInt(1, bookId);
                        issueStmt.setInt(2, memberId);
                        issueStmt.executeUpdate();
                    }

                    String updateQuery = "UPDATE books SET available_copies = available_copies - 1 WHERE id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                        updateStmt.setInt(1, bookId);
                        updateStmt.executeUpdate();
                    }
                    System.out.println("Book Issued Successfully!\n");
                } else {
                    System.out.println("Book is not available or does not exist!\n");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error issuing book: " + e.getMessage());
        }
    }

    // Return Book Logic with Fine Calculation
    public void returnBook(int txId) {
        try (Connection conn = getConnection()) {
            String checkQuery = "SELECT book_id, DATEDIFF(CURRENT_DATE, issue_date) AS days_borrowed FROM transactions WHERE id = ? AND return_date IS NULL";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, txId);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    int bookId = rs.getInt("book_id");
                    int daysBorrowed = rs.getInt("days_borrowed");
                    double fine = 0.0;

                    if (daysBorrowed > 14) {
                        fine = (daysBorrowed - 14) * 2.0;
                        System.out.println("Book is returned late! Total Fine: $" + fine);
                    } else {
                        System.out.println("Book returned on time. No fine.");
                    }

                    String updateTxQuery = "UPDATE transactions SET return_date = CURRENT_DATE, fine = ? WHERE id = ?";
                    try (PreparedStatement updateTxStmt = conn.prepareStatement(updateTxQuery)) {
                        updateTxStmt.setDouble(1, fine);
                        updateTxStmt.setInt(2, txId);
                        updateTxStmt.executeUpdate();
                    }

                    String updateBookQuery = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";
                    try (PreparedStatement updateBookStmt = conn.prepareStatement(updateBookQuery)) {
                        updateBookStmt.setInt(1, bookId);
                        updateBookStmt.executeUpdate();
                    }
                    System.out.println("Book Returned Successfully!\n");
                } else {
                    System.out.println("Transaction ID not found or Book already returned.\n");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
        }
    }
}
