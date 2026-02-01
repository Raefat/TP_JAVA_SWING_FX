/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.dao;

import com.evenementiel.model.Evenement;
import com.evenementiel.model.Inscription;
import com.evenementiel.model.Participant;
import com.evenementiel.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InscriptionDAO {
    private EvenementDAO evenementDAO = new EvenementDAO();
    private ParticipantDAO participantDAO = new ParticipantDAO();
    
    public void create(Inscription inscription) throws SQLException{
        String sql = "INSERT INTO inscription (evenement_id, participant_id, date_inscription) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1,inscription.getEvenement().getId());
            pstmt.setInt(2,inscription.getParticipant().getId());
            pstmt.setString(3, inscription.getDateInscription().toString());
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    inscription.setId(rs.getInt(1));
                }
            }
        }
    }
    public List<Inscription> findAll() throws SQLException {
        List<Inscription> inscriptions = new ArrayList<>();
        String sql = "SELECT * FROM inscription ORDER BY date_inscription DESC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                inscriptions.add(extractInscription(rs));
            }
        }
        return inscriptions;
    }
    public List<Inscription> findByEvenement(int evenementId) throws SQLException {
        List<Inscription> inscriptions = new ArrayList<>();
        String sql = "SELECT * FROM inscription WHERE evenement_id = ? ORDER BY date_inscription";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, evenementId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    inscriptions.add(extractInscription(rs));
                }
            }
        }
        return inscriptions;
    }
    public List<Inscription> findByParticipant(int participantId) throws SQLException {
        List<Inscription> inscriptions = new ArrayList<>();
        String sql = "SELECT * FROM inscription WHERE participant_id = ? ORDER BY date_inscription DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, participantId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    inscriptions.add(extractInscription(rs));
                }
            }
        }
        return inscriptions;
    }
    public int countParticipants(int evenementId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscription WHERE evenement_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, evenementId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
    public Map<String, Integer> getParticipantsParEvenement() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT e.titre, COUNT(i.id) as nombre " +
                    "FROM evenement e LEFT JOIN inscription i ON e.id = i.evenement_id " +
                    "GROUP BY e.id, e.titre " +
                    "ORDER BY e.date";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stats.put(rs.getString("titre"), rs.getInt("nombre"));
            }
        }
        return stats;
    }
    public boolean isAlreadyRegistered(int evenementId, int participantId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscription WHERE evenement_id = ? AND participant_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, evenementId);
            pstmt.setInt(2, participantId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM inscription WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    private Inscription extractInscription(ResultSet rs) throws SQLException {
        Evenement evenement = evenementDAO.findById(rs.getInt("evenement_id"));
        Participant participant = participantDAO.findById(rs.getInt("participant_id"));
        return new Inscription(
            rs.getInt("id"),
            evenement,
            participant,
            LocalDate.parse(rs.getString("date_inscription"))
        );
    }
    
}
