
package com.bookexchange;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BookDAO {

    // Add a book
    public boolean addBook(Book book) {

        String sql = """
            INSERT INTO books
            (owner_id, title, author, category, book_condition)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, book.getOwnerId());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setString(4, book.getCategory());
            statement.setString(5, book.getBookCondition());

            statement.executeUpdate();

            System.out.println("Book added successfully!");
            return true;

        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
            return false;
        }
    }

    // View available books
    public void viewBooks(int currentUserId) {

        String sql = """
            SELECT book_id, title, author, category, book_condition
            FROM books
            WHERE availability = 'AVAILABLE'
            AND owner_id <> ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, currentUserId);

            ResultSet result = statement.executeQuery();

            System.out.println("\n===== AVAILABLE BOOKS =====");

            boolean found = false;

            while (result.next()) {

                found = true;

                System.out.println("\nBook ID: " + result.getInt("book_id"));
                System.out.println("Title: " + result.getString("title"));
                System.out.println("Author: " + result.getString("author"));
                System.out.println("Category: " + result.getString("category"));
                System.out.println("Condition: " + result.getString("book_condition"));
            }

            if (!found) {
                System.out.println("No books available from other students.");
            }

        } catch (SQLException e) {
            System.out.println("Error viewing books: " + e.getMessage());
        }
    }

public void searchBook(String searchTitle) {

    String sql = """
        SELECT book_id, title, author, category, book_condition
        FROM books
        WHERE LOWER(title) LIKE LOWER(?)
        AND availability = 'AVAILABLE'
        """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, "%" + searchTitle + "%");

        ResultSet result = statement.executeQuery();

        boolean found = false;

        System.out.println("\n===== SEARCH RESULTS =====");

        while (result.next()) {

            found = true;

            System.out.println("\nBook ID: " + result.getInt("book_id"));
            System.out.println("Title: " + result.getString("title"));
            System.out.println("Author: " + result.getString("author"));
            System.out.println("Category: " + result.getString("category"));
            System.out.println("Condition: " + result.getString("book_condition"));
        }

        if (!found) {
            System.out.println("No matching books found.");
        }

    } catch (SQLException e) {
        System.out.println("Search error: " + e.getMessage());
    }
}

public void sendExchangeRequest(int bookId, int requesterId) {

    String sql = """
        INSERT INTO exchange_requests
        (book_id, requester_id, owner_id, status)
        SELECT book_id, ?, owner_id, 'PENDING'
        FROM books
        WHERE book_id = ?
        AND owner_id <> ?
        AND availability = 'AVAILABLE'
        """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, requesterId);
        statement.setInt(2, bookId);
        statement.setInt(3, requesterId);

        int rows = statement.executeUpdate();

        if (rows > 0) {
            System.out.println("Exchange request sent successfully!");
        } else {
            System.out.println("Invalid book ID or book is not available.");
        }

    } catch (SQLException e) {
        System.out.println("Error sending request: " + e.getMessage());
    }
}

public void viewRequests(int ownerId) {

    String sql = """
        SELECT er.request_id, b.title, u.name, er.status
        FROM exchange_requests er
        JOIN books b ON er.book_id = b.book_id
        JOIN users u ON er.requester_id = u.user_id
        WHERE er.owner_id = ?
        AND er.status = 'PENDING'
        """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, ownerId);

        ResultSet result = statement.executeQuery();

        boolean found = false;

        System.out.println("\n===== RECEIVED REQUESTS =====");

        while (result.next()) {

            found = true;

            System.out.println("\nRequest ID: " + result.getInt("request_id"));
            System.out.println("Book: " + result.getString("title"));
            System.out.println("Requested By: " + result.getString("name"));
            System.out.println("Status: " + result.getString("status"));
        }

        if (!found) {
            System.out.println("No pending requests found.");
        }

    } catch (SQLException e) {
        System.out.println("Error viewing requests: " + e.getMessage());
    }
}

public void updateRequestStatus(int requestId, int ownerId, String status) {

    String sql = """
        UPDATE exchange_requests
        SET status = ?
        WHERE request_id = ?
        AND owner_id = ?
        AND status = 'PENDING'
        """;

    try (Connection connection = DBConnection.getConnection()) {

        connection.setAutoCommit(false);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, requestId);
            statement.setInt(3, ownerId);

            int rows = statement.executeUpdate();

            if (rows > 0) {

                if (status.equals("ACCEPTED")) {

                    String bookSql = """
                        UPDATE books
                        SET availability = 'EXCHANGED'
                        WHERE book_id = (
                            SELECT book_id
                            FROM exchange_requests
                            WHERE request_id = ?
                        )
                        """;

                    try (PreparedStatement bookStatement =
                             connection.prepareStatement(bookSql)) {

                        bookStatement.setInt(1, requestId);
                        bookStatement.executeUpdate();
                    }
                }

                connection.commit();
                System.out.println("Request " + status.toLowerCase() + " successfully!");

            } else {

                connection.rollback();
                System.out.println("Invalid request ID or request already processed.");
            }

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }

    } catch (SQLException e) {
        System.out.println("Error updating request: " + e.getMessage());
    }
}


}
