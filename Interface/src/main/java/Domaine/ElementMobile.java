/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Domaine;

import java.util.UUID;

/**
 *
 * @author danga
 */
public abstract class ElementMobile
{
    private final String id = UUID.randomUUID().toString();
    private String nom;
    private int positionX, positionY;
    private int largeur;
    private int longueur;

    protected ElementMobile(String nom, int positionX, int positionY, int largeur, int longueur)
    {
        setNom(nom);
        setPosition(positionX, positionY);
        setDimensions(largeur, longueur);
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Nom invalide");
        this.nom = nom.trim();
    }

    public void setPosition(int x, int y) {
        if (x < 0 || y < 0) throw new IllegalArgumentException("Position invalide");
        this.positionX = x; this.positionY = y;
    }

    public void setDimensions(int largeur, int longueur) {
        if (largeur <= 0 || longueur <= 0)
            throw new IllegalArgumentException("Dimensions invalides");
        this.largeur   = largeur;
        this.longueur= longueur;

    }
    public String getId()           { return id; }
    public String getNom()          { return nom; }
    public int getX()               { return positionX; }
    public int getY()               { return positionY; }
    public int getLargeur()         { return largeur; }
    public int getLongueur()      { return longueur; }



}

