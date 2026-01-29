package com.example.studentclub;

import java.sql.*;
import java.util.Scanner;

public class studentclub {

    private static final String URL = "jdbc:postgresql://localhost:5432/student_clubs_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "glxbispvkm"; // <-- СВОЙ ПАРОЛЬ

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- STUDENT CLUBS MENU ---");
            System.out.println("1 - Create club");
            System.out.println("2 - Read all clubs");
            System.out.println("3 - Read club by ID");
            System.out.println("4 - Update club");
            System.out.println("5 - Delete club");
            System.out.println("6 - Exit");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> createClub(sc);
                case 2 -> readAllClubs();
                case 3 -> readClubById(sc);
                case 4 -> updateClub(sc);
                case 5 -> deleteClub(sc);
                case 6 -> {
                    System.out.println("Bye!");
                    return;
                }
                default -> System.out.println("Invalid option");
            }
        }
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static void createClub(Scanner sc) {
        try (Connection conn = connect()) {
            System.out.print("Club name: ");
            String name = sc.nextLine();

            if (clubExists(conn, name)) {
                System.out.println("Club already exists");
                return;
            }

            System.out.print("Leader name: ");
            String leader = sc.nextLine();

            System.out.print("Members count: ");
            int members = sc.nextInt();

            System.out.print("Founded year: ");
            int year = sc.nextInt();
            sc.nextLine();

            if (members < 0 || year < 0) {
                System.out.println("Numbers cannot be negative");
                return;
            }

            String sql = "INSERT INTO clubs (club_name, leader_name, members_count, founded_year) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, leader);
            ps.setInt(3, members);
            ps.setInt(4, year);
            ps.executeUpdate();

            System.out.println("Club created!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void readAllClubs() {
        try (Connection conn = connect()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM clubs");

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                                rs.getString("club_name") + " | " +
                                rs.getString("leader_name") + " | " +
                                rs.getInt("members_count") + " | " +
                                rs.getInt("founded_year")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void readClubById(Scanner sc) {
        try (Connection conn = connect()) {
            System.out.print("Enter ID: ");
            int id = sc.nextInt();

            PreparedStatement ps = conn.prepareStatement("SELECT * FROM clubs WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Name: " + rs.getString("club_name"));
                System.out.println("Leader: " + rs.getString("leader_name"));
            } else {
                System.out.println("Not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void updateClub(Scanner sc) {
        try (Connection conn = connect()) {
            System.out.print("ID: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("New leader: ");
            String leader = sc.nextLine();

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE clubs SET leader_name=? WHERE id=?"
            );
            ps.setString(1, leader);
            ps.setInt(2, id);
            ps.executeUpdate();

            System.out.println("Updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void deleteClub(Scanner sc) {
        try (Connection conn = connect()) {
            System.out.print("ID: ");
            int id = sc.nextInt();

            PreparedStatement ps = conn.prepareStatement("DELETE FROM clubs WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();

            System.out.println("Deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean clubExists(Connection conn, String name) throws SQLException {
        PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM clubs WHERE club_name=?");
        ps.setString(1, name);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }
}

