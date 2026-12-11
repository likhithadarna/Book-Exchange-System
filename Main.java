
package com.bookexchange;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        DatabaseSetup.createTables();

        UserDAO userDAO = new UserDAO();
        BookDAO bookDAO = new BookDAO();

        System.out.println("\n================================");
        System.out.println("      BOOK EXCHANGE SYSTEM");
        System.out.println("================================");

        System.out.println("1. Student Registration");
        System.out.println("2. Student Login");
        System.out.print("Choose an option: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {

            System.out.println("\n===== STUDENT REGISTRATION =====");

            System.out.print("Enter your name: ");
            String name = scanner.nextLine();

            System.out.print("Enter your email: ");
            String email = scanner.nextLine();

            System.out.print("Enter your password: ");
            String password = scanner.nextLine();

            System.out.print("Enter your phone: ");
            String phone = scanner.nextLine();

            User user = new User(name, email, password, phone);

            userDAO.registerUser(user);

        } else if (choice == 2) {

            System.out.println("\n===== STUDENT LOGIN =====");

            System.out.print("Enter your email: ");
            String email = scanner.nextLine();

            System.out.print("Enter your password: ");
            String password = scanner.nextLine();

            boolean loggedIn = userDAO.loginUser(email, password);

            if (loggedIn) {

                int userId = userDAO.getUserId(email);

                System.out.println("\n===== STUDENT MENU =====");
                System.out.println("1. Add Book");
                System.out.println("2. View Available Books");
                System.out.println("3. Search Books");
                System.out.println("4. Send Exchange Request");
                System.out.println("5. View Received Requests");
                System.out.println("6. Accept or Reject Request");

                System.out.print("Choose an option: ");

                int bookChoice = scanner.nextInt();
                scanner.nextLine();

                if (bookChoice == 1) {

                    System.out.print("Enter book title: ");
                    String title = scanner.nextLine();

                    System.out.print("Enter author: ");
                    String author = scanner.nextLine();

                    System.out.print("Enter category: ");
                    String category = scanner.nextLine();

                    System.out.print("Enter book condition: ");
                    String condition = scanner.nextLine();

                    Book book = new Book(
                        userId, title, author, category, condition
                    );

                    bookDAO.addBook(book);

                } else if (bookChoice == 2) {

                    bookDAO.viewBooks(userId);

                } else if (bookChoice == 3) {

                    System.out.print("Enter book title to search: ");
                    String searchTitle = scanner.nextLine();

                    bookDAO.searchBook(searchTitle);

                } else if (bookChoice == 4) {

                    System.out.print("Enter Book ID: ");
                    int bookId = scanner.nextInt();
                    scanner.nextLine();

                    bookDAO.sendExchangeRequest(bookId, userId);

                } else if (bookChoice == 5) {

                    bookDAO.viewRequests(userId);

                } else if (bookChoice == 6) {

                    System.out.print("Enter Request ID: ");
                    int requestId = scanner.nextInt();
                    scanner.nextLine();

                    System.out.println("1. Accept Request");
                    System.out.println("2. Reject Request");
                    System.out.print("Choose an option: ");

                    int requestChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (requestChoice == 1) {

                        bookDAO.updateRequestStatus(
                            requestId, userId, "ACCEPTED"
                        );

                    } else if (requestChoice == 2) {

                        bookDAO.updateRequestStatus(
                            requestId, userId, "REJECTED"
                        );

                    } else {

                        System.out.println("Invalid option!");
                    }

                } else {

                    System.out.println("Invalid option!");
                }
            }

        } else {

            System.out.println("Invalid option!");
        }

        scanner.close();
    }
}
