/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.dao;

import com.evenementiel.model.Evenement;
import com.evenementiel.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author raf
 */
public class EvenementDAO {
    public void create(Evenement evenement) throws SQLException{
        String sql = "INSERT INTO evenement (titre, lieu, date, capacite_max) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
        {
            pstmt.setString(1, evenement.getTitre());
            pstmt.setString(2, evenement.getLieu());
            pstmt.setString(3, evenement.getDate().toString());
            pstmt.setInt(4, evenement.getCapaciteMax());
            pstmt.executeUpdate();
            try(ResultSet rs = pstmt.getGeneratedKeys()){
                if(rs.next()){
                    evenement.setId(rs.getInt(1));
                }
            }
        }
    }
    public List<Evenement> findAll() throws SQLException{
        List<Evenement> evenements = new ArrayList<>();
        String sql = "SELECT * FROM evenement ORDER BY date";
        try(Connection cnx = DatabaseManager.getConnection();
                Statement stmt = cnx.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
                )
        {
            while(rs.next())
            {
                evenements.add(extractEvenement(rs));
            }
        }
        return evenements;
    }
    
    public Evenement findById(int id) throws SQLException{
        String sql = "SELECT * FROM evenement WHERE id = ?";
        
        try(Connection cnx = DatabaseManager.getConnection();
                PreparedStatement pstmt = cnx.prepareStatement(sql))
        {
            pstmt.setInt(1, id);
            try(ResultSet rs = pstmt.executeQuery())
            {
                if(rs.next())
                   return extractEvenement(rs);
            }
            
        }
        return null;
    }
    public List<Evenement> findByLieu(String lieu) throws SQLException {
        List<Evenement> evenements = new ArrayList<>();
        String sql = "SELECT * FROM evenement WHERE lieu LIKE ? ORDER BY date";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + lieu + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    evenements.add(extractEvenement(rs));
                }
            }
        }
        return evenements;
    }
    public List<Evenement> findByDate(LocalDate date) throws SQLException {
        List<Evenement> evenements = new ArrayList<>();
        String sql = "SELECT * FROM evenement WHERE date = ? ORDER BY date";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, date.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    evenements.add(extractEvenement(rs));
                }
            }
        }
        return evenements;
    }
    public void update(Evenement evenement) throws SQLException {
        String sql = "UPDATE evenement SET titre = ?, lieu = ?, date = ?, capacite_max = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, evenement.getTitre());
            pstmt.setString(2, evenement.getLieu());
            pstmt.setString(3, evenement.getDate().toString());
            pstmt.setInt(4, evenement.getCapaciteMax());
            pstmt.setInt(5, evenement.getId());
            pstmt.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM evenement WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    private Evenement extractEvenement(ResultSet rs) throws SQLException {
        return new Evenement(
                rs.getInt("id"),
                rs.getString("titre"),
                rs.getString("lieu"),
                LocalDate.parse(rs.getString("date")),
                rs.getInt("capacite_max")
        );
    }
}
