/**
 * @file Drain.java
 * @brief Implémente la classe Drain
 * Cette classe permet d'initialiser un objet Drain qui sera
 * utile lors de la manipulation des éléments mobiles avec drain
 */

package Domaine;

import java.util.UUID;

public class Drain {

    private Point position;
    private int diametre;
    private String id = UUID.randomUUID().toString();
    private int buffer = 6;
    private boolean selectionne;
    private boolean isInMur = false;
    private String directionMur;

    /**
     * @brief Constructeur de la classe Drain
     * @param position un objet de la classe Point représentant la position du drain
     * @param diametre un entier représentant le diamètre du drain
     */
    public Drain(Point position, int diametre) {
        this.position = position;
        this.diametre = diametre;
    }

    /**
     * @brief Permet d'accéder à la position du drain
     * @return un objet Point représentant la position du drain
     */
    public Point getPosition() {
        return position;
    }

    /**
     * @brief Permet d'accéder à la position du drain par rapport à l'axe des abscisses
     * @return La position du drain par rapport à l'axe des abscisses
     */
    public int getPositionX(){
        return getPosition().getPositionX();
    }

    /**
     * @brief Permet d'accéder à la position du drain par rapport à l'axe des ordonnées
     * @return La position du drain par rapport à l'axe des ordonnées
     */
    public int getPositionY(){
        return getPosition().getPositionY();
    }

    /**
     * @brief Permet d'accéder au diamètre du drain
     * @return Le diamètre du drain de l'élément
     */
    public int getDiametre(){
        return diametre;
    }

    /**
     * @brief Permet de récupérer l'identifiant du drain
     * @return un String représentant l'identifiant du drain
     */
    public String getId(){
        return id;
    }

    /**
     * @brief Permet de récupérer la valeur du buffer
     * @return un entier représentant la valeur du buffer du drain
     */
    public int getBuffer(){
        return buffer;
    }

    /**
     * @brief Permet de modifier le diamètre du drain
     * @param positionX un entier indiquant la nouvelle position par rapport à l'axe des abcisses
     * @param positionY un entier indiquant la nouvelle position par rapport à l'axe des ordonnées
     */
    public void setPosition(int positionX, int positionY){
        this.position = new Point(positionX, positionY);
    }

    /**
     * @brief Permet de modifier la valeur du buffer du drain
     * @param buffer un entier qui représente la valeur du buffer
     */
    public void setBuffer(int buffer){
        this.buffer = buffer;
    }

    /**
      * @brief Permet de modifier la taille du diamètre
      * @param newDiam un entier représentant la nouvelle taille du diamètre
     */
    public void setDiametre(int newDiam){
        this.diametre = newDiam;
    }

    /**
     * @brief Permet de modifier l'identifant du drain pour concorder avec celui du meuble
     * @param id un String représentant l'identifiant du drain
     */
    public void setID(String id){
        this.id = id;
    }

    /**
     * @brief Getter de la variable selectionne
     * @return Retourne l'état du boolean de la variable selectionne
     */
    public boolean getSelectionne() { return selectionne; }

    /**
     * @brief Donne un valeur boolean à la variable selectionne
     * @param selectionne Un boolean représentant l'état selectionne
     */
    public void setSelectionne(boolean selectionne) { this.selectionne = selectionne; }

    /**
     * @brief Permet de savoir si le drain est dans le mur ou non
     * @return un boolean indiquant si le drain est dans le mur
     */
    public boolean getIsInMur() {
        return isInMur;
    }

    /**
     * @brief Permet d'indiquer si un drain est dans le mur ou non
     * @param isInMur un boolean indiquant si le drain est dans le mur
     */
    public void setInMur(boolean isInMur) {
        this.isInMur = isInMur;
    }

    public String getDirectionMur() {
        return directionMur;
    }

    public void setDirectionMur(String directionMur) {
        this.directionMur = directionMur;
    }

}
