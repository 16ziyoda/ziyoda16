package org.example;

import java.sql.*;
import java.util.Scanner;

public class AuthorsBrowser {
    public static void main(String[] args) {
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Authors")) {

            System.out.println("All authors:");

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("AuthorID")
                        + " | " + rs.getString("FirstName")
                        + " " + rs.getString("LastName"));
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        Scanner input = new Scanner(System.in);

        System.out.print("Enter last-name prefix to search: ");
        String prefix = input.nextLine();

        String sql = "SELECT * FROM Authors WHERE LastName LIKE ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, prefix + "%");

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println("ID: " + rs.getInt("AuthorID")
                        + " | " + rs.getString("FirstName")
                        + " " + rs.getString("LastName"));
            }

            if (!found) {
                System.out.println("No results found.");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}