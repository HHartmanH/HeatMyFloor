/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Domaine;
/**
 * Classe abstraite représentant la forme de la salle de bain.
 *
 * Responsable uniquement de la logique géométrique :
 *  - savoir si un point est dans la pièce
 *  - savoir si un meuble (rectangle) tient dans la pièce
 *  - fournir une bounding box (utile pour affichage & validations)
 *
 * Les classes concrètes :
 *  - Rectangulaire (L3)
 *  - Irreguliere (plus tard)
 */
public abstract class Forme {

    /**
     * Vérifie si un point (x,y) est dans la forme.
     * @param x
     * @param y
     * @return
     */
    public abstract boolean containsPoint(int x, int y);

    /**
     * Vérifie si un rectangle (un meuble) de dimension (l,p)
     * placé à (x,y) est complètement dans la forme.
     * @param newWidth
     * @param x
     * @param y
     * @param l
     * @param p
     * @return
     */

    public abstract boolean redimensionner(int newWidth, int newLength);

    public abstract boolean rectInside(int x, int y, int l, int p);

    /**
     * Retourne la largeur totale de la forme (bounding box).
     * @return
     */
    public abstract int getWidth();

    /**
     * Retourne la longueur totale de la forme (bounding box).
     * @return
     */
    public abstract int getLength();
}
