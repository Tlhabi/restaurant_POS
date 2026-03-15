package com.example.foodrestaurantsystem;

import java.io.*;
import java.util.HashMap;

public class Login {

    private static final String FILE_NAME = "users.txt";
    private static HashMap<String, String> users = new HashMap<>();

    // Load users from file when app starts
    public static void loadUsers() {
        users.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    users.put(parts[0], parts[1]);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet - create with default user
            createDefaultUser();
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    // Create default user if file doesn't exist
    private static void createDefaultUser() {
        users.put("admin", "admin123");
        saveUsers();
    }

    // Save all users to file
    public static void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (String username : users.keySet()) {
                writer.println(username + "," + users.get(username));
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    // Check login
    public static boolean checkLogin(String username, String password) {
        String storedPassword = users.get(username);
        return storedPassword != null && storedPassword.equals(password);
    }

    // Add new user (optional)
    public static boolean addUser(String username, String password) {
        if (users.containsKey(username)) {
            return false; // User already exists
        }
        users.put(username, password);
        saveUsers();
        return true;
    }
}