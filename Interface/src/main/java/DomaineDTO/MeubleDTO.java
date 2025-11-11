/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DomaineDTO;

/**
 *
 * @author danga
 */
public class MeubleDTO {
    public final String id;
    public final String nom;
    public final int x;
    public final int y;
    public final int largeur;
    public final int longueur;

    public MeubleDTO (String id, String nom, int x, int y, int largeur, int longueur)
    {
        this.id = id;
        this.nom=nom;
        this.x=x;
        this.y=y;
        this.largeur=largeur;
        this.longueur=longueur;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getLargeur() { return largeur; }
    public int getLongueur() { return longueur; }

}
