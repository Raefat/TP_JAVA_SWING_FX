/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.model;


import java.util.Objects;

/**
 *
 * @author raf
 */
public class Participant {
    private int id;
    private String nom;
    private String email;
    private String organisation;
    
    public Participant() {}
    public Participant(String nom, String email, String organisation) {
        this.nom = nom;
        this.email = email;
        this.organisation = organisation;
    }
    public Participant(int id, String nom, String email, String organisation) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.organisation = organisation;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public String getOrganisation() {
        return organisation;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setOrganisation(String organisation) {
        this.organisation = organisation;
    }

    @Override
    public String toString() {
        return "Participant{" + "id=" + id + ", nom=" + nom + ", email=" + email + ", organisation=" + organisation + '}';
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 53 * hash + this.id;
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Participant other = (Participant) obj;
        return this.id == other.id;
    }
}
