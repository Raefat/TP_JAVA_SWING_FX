/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.evenementiel.model;


import java.time.LocalDate;
import java.util.Objects;

/**
 *
 * @author raefet
 */
public class Evenement {
    private int id;
    private String titre;
    private String lieu;
    private LocalDate date;
    private int capaciteMax;
    
    public Evenement(){}
    
  
    public Evenement(String titre,String lieu,LocalDate date,int capaciteMax){
        this.titre = titre;
        this.lieu = lieu;
        this.date = date;
        this.capaciteMax = capaciteMax;
    }
    public Evenement(int id, String titre, String lieu, LocalDate date, int capaciteMax) {
        this.id = id;
        this.titre = titre;
        this.lieu = lieu;
        this.date = date;
        this.capaciteMax = capaciteMax;
    }
    
    public int getId(){
        return id;
    }
    public void setId(int id){
        this.id = id;
    }
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getLieu() {
        return lieu;
    }
    
    public void setLieu(String lieu) {
        this.lieu = lieu;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public int getCapaciteMax() {
        return capaciteMax;
    }
    
    public void setCapaciteMax(int capaciteMax) {
        this.capaciteMax = capaciteMax;
    }
    @Override
    public String toString() {
        return titre + " - " + lieu + " (" + date + ")";
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Evenement that = (Evenement) o;
        return id == that.id;
    }
     @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
}
