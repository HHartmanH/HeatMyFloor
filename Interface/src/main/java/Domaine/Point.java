/**
 * @file Point.java
 * @brief Classe représentant un point dans le plan de la salle de bain.
 * Cette classe encapsule une paire de coordonnées (x, y) correspondant à la position
 * d’un objet (meuble, node, etc.) dans la grille de la salle de bain.
 * Elle est utilisée dans plusieurs classes du domaine, notamment @ref ElementMobile
 * et @ref SalleDeBain.
 */
package Domaine;

/**
 * @class Point
 * @brief Représente une position bidimensionnelle dans le quadrillage.
 * Un objet `Point` définit une position fixe à l’aide de deux entiers :
 * - `positionX` : coordonnée sur l’axe des abscisses (horizontal),
 * - `positionY` : coordonnée sur l’axe des ordonnées (vertical).
 * Les points sont utilisés pour situer les meubles, les nodes et d’autres
 * éléments spatiaux de la salle de bain.
 */
public class Point {

    /** @brief Coordonnée X du point (axe des abscisses). */
    private int positionX;
    /** @brief Coordonnée Y du point (axe des ordonnées). */
    private int positionY;

    /**
     * @brief Constructeur de la classe Point.
     * Initialise un point à une position donnée dans le plan de la salle.
     * @param positionX Coordonnée sur l’axe des abscisses (horizontal).
     * @param positionY Coordonnée sur l’axe des ordonnées (vertical).
     */
    public Point(int positionX, int positionY) {
        this.positionX = positionX;
        this.positionY = positionY;
    }

    /**
     * @brief Retourne la coordonnée X du point.
     * @return La position sur l’axe des abscisses.
     */
    public int getPositionX() {
        return positionX;
    }

    /**
     * @brief Retourne la coordonnée Y du point.
     * @return La position sur l’axe des ordonnées.
     */
    public int getPositionY() {
        return positionY;
    }
}
