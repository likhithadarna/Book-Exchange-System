
package com.bookexchange;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    public static void createTables() {

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {

            String usersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    email VARCHAR(150) NOT NULL UNIQUE,
                    password_hash VARCHAR(255) NOT NULL,
                    phone VARCHAR(15)
                )
                """;

            statement.execute(usersTable);

            String booksTable = """
                CREATE TABLE IF NOT EXISTS books (
                    book_id INT AUTO_INCREMENT PRIMARY KEY,
                    owner_id INT NOT NULL,
                    title VARCHAR(200) NOT NULL,
                    author VARCHAR(150) NOT NULL,
                    category VARCHAR(100),
                    book_condition VARCHAR(50),
                    availability VARCHAR(30) DEFAULT 'AVAILABLE',
                    FOREIGN KEY (owner_id) REFERENCES users(user_id)
                )
                """;

            statement.execute(booksTable);

            String requestsTable = """
                CREATE TABLE IF NOT EXISTS exchange_requests (
                    request_id INT AUTO_INCREMENT PRIMARY KEY,
                    book_id INT NOT NULL,
                    requester_id INT NOT NULL,
                    owner_id INT NOT NULL,
                    status VARCHAR(30) DEFAULT 'PENDING',
                    FOREIGN KEY (book_id) REFERENCES books(book_id),
                    FOREIGN KEY (requester_id) REFERENCES users(user_id),
                    FOREIGN KEY (owner_id) REFERENCES users(user_id)
                )
                """;

            statement.execute(requestsTable);

            System.out.println("Users table created!");
            System.out.println("Books table created!");
            System.out.println("Exchange requests table created!");

        } catch (SQLException e) {
            System.out.println("Error creating database tables!");
            e.printStackTrace();
        }
    }
}
