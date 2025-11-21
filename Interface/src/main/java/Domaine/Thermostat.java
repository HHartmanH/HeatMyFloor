package Domaine;

/**
* @class Thermostat
* @brief Représente un thermostat de taille 1x1 dans la salle de bain.
*
* Un thermostat est caractérisé par :
* - sa position sur la grille (coordonnées x, y) ;
* - un identifiant unique (id) pour le retrouver et le manipuler.
*/
public class Thermostat {

    //Position du thermostat dans la salle
    private Point position;

    /**
     * @brief Constructeur du thermostat.
     * @param position Objet {@link Point} représentant la position initiale.
     */
    public Thermostat(Point position) {
        this.position = position;
    }

    /**
     * @brief Retourne la position actuelle du thermostat.
     * @return Objet {@link Point} correspondant à la position (x, y).
     */
    public Point getPosition() {
        return position;
    }

    /**
     * @brief Met à jour la position du thermostat.
     * @param x Nouvelle coordonnée X.
     * @param y Nouvelle coordonnée Y.
     */
    public void setPosition(int x, int y) {
        this.position = new Point(x, y);
    }

    /**
     * @brief Retourne la coordonnée X du thermostat.
     */
    public int getPositionX() {
        return position.getPositionX();
    }

    /**
     * @brief Retourne la coordonnée Y du thermostat.
     */
    public int getPositionY() {
        return position.getPositionY();
    }
}
