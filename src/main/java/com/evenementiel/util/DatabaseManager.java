/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
/**
 *
 * @author raf
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:evenementiel.db";
    private static Connection connection = null;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
        }
        return connection;
    }
    private static void initializeDatabase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Table Evenement
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS evenement (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titre TEXT NOT NULL, " +
                "lieu TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "capacite_max INTEGER NOT NULL)"
            );
            
            // Table Participant
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS participant (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "organisation TEXT)"
            );
            
            // Table Inscription
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS inscription (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "evenement_id INTEGER NOT NULL, " +
                "participant_id INTEGER NOT NULL, " +
                "date_inscription TEXT NOT NULL, " +
                "FOREIGN KEY (evenement_id) REFERENCES evenement(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (participant_id) REFERENCES participant(id) ON DELETE CASCADE, " +
                "UNIQUE(evenement_id, participant_id))"
            );
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
