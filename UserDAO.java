
package com.bookexchange;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {

    // Student Registration
    public boolean registerUser(User user) {

        String sql = """
            INSERT INTO users (name, email, password_hash, phone)
            VALUES (?, ?, ?, ?)
            """;

        String hashedPassword = BCrypt.hashpw(
            user.getPassword(),
            BCrypt.gensalt()
        );

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, hashedPassword);
            statement.setString(4, user.getPhone());

            statement.executeUpdate();

            System.out.println("Student registered successfully!");

            return true;

        } catch (SQLException e) {

            if (e.getSQLState() != null &&
                e.getSQLState().startsWith("23")) {

                System.out.println("This email is already registered.");

            } else {
                System.out.println("Registration failed: " + e.getMessage());
            }

            return false;
        }
    }

    // Student Login
    public boolean loginUser(String email, String password) {

        String sql = "SELECT password_hash FROM users WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String storedPassword = result.getString("password_hash");

                    if (BCrypt.checkpw(password, storedPassword)) {
                        System.out.println("Login successful!");
                        return true;
                    }
                }

                System.out.println("Invalid email or password.");
                return false;
            }

        } catch (SQLException e) {

            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }

public int getUserId(String email) {

    String sql = "SELECT user_id FROM users WHERE email = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, email);

        try (ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt("user_id");
            }
        }

    } catch (SQLException e) {
        System.out.println("Error finding student: " + e.getMessage());
    }

    return -1;
}

}
