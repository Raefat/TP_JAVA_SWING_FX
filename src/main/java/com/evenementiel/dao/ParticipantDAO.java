/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.dao;

import com.evenementiel.model.Participant;
import com.evenementiel.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author raf
 */
public class ParticipantDAO {
    public void create(Participant participant) throws SQLException {
        String sql = "INSERT INTO participant (nom, email, organisation) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, participant.getNom());
            pstmt.setString(2, participant.getEmail());
            pstmt.setString(3, participant.getOrganisation());
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    participant.setId(rs.getInt(1));
                }
            }
        }
    }
    
    public List<Participant> findAll() throws SQLException {
        List<Participant> participants = new ArrayList<>();
        String sql = "SELECT * FROM participant ORDER BY nom";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                participants.add(extractParticipant(rs));
            }
        }
        return participants;
    }
    
    public Participant findById(int id) throws SQLException {
        String sql = "SELECT * FROM participant WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractParticipant(rs);
                }
            }
        }
        return null;
    }
    
    public Participant findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM participant WHERE email = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractParticipant(rs);
                }
            }
        }
        return null;
    }
    
    public void update(Participant participant) throws SQLException {
        String sql = "UPDATE participant SET nom = ?, email = ?, organisation = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, participant.getNom());
            pstmt.setString(2, participant.getEmail());
            pstmt.setString(3, participant.getOrganisation());
            pstmt.setInt(4, participant.getId());
            pstmt.executeUpdate();
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM participant WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    
    private Participant extractParticipant(ResultSet rs) throws SQLException {
        return new Participant(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("email"),
            rs.getString("organisation")
        );
    }
}
