/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 *
 * @author raf
 */
public class Inscription {
    private int id;
    private Evenement evenement;
    private Participant participant;
    private LocalDate dateInscription;
    
    public Inscription() {}

    public Inscription(Evenement evenement, Participant participant, LocalDate dateInscription) {
        this.evenement = evenement;
        this.participant = participant;
        this.dateInscription = dateInscription;
    }
    public Inscription(int id, Evenement evenement, Participant participant, LocalDate dateInscription) {
        this.id = id;
        this.evenement = evenement;
        this.participant = participant;
        this.dateInscription = dateInscription;
    }
     // Getters et Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public Evenement getEvenement() {
        return evenement;
    }
    
    public void setEvenement(Evenement evenement) {
        this.evenement = evenement;
    }
    
    public Participant getParticipant() {
        return participant;
    }
    
    public void setParticipant(Participant participant) {
        this.participant = participant;
    }
    
    public LocalDate getDateInscription() {
        return dateInscription;
    }
    
    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Inscription that = (Inscription) o;
        return id == that.id;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
