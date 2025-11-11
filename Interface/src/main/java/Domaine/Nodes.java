/**
 * @file Nodes.java
 * @brief Représentation d’un point (ou cellule) du quadrillage d’une salle de bain.
 * Cette classe modélise une case du plan (grille) de la salle de bain.
 * Chaque node (ou cellule) contient ses coordonnées, son état (occupée ou libre),
 * ainsi que ses éventuels voisins.
 * Elle est utilisée par la classe @ref SalleDeBain pour gérer la disposition
 * spatiale des meubles et vérifier la disponibilité des zones.
 */
package Domaine;

import java.util.ArrayList;
import java.util.List;


/**
 * @class Nodes
 * @brief Représente un point (ou une cellule) de la grille de la salle de bain.
 * Chaque node est caractérisée par :
 * - ses coordonnées `(x, y)` dans la grille,
 * - son état d’occupation (`occupe`),
 * - son accessibilité (`zoneDisponible`),
 * - et une liste de ses voisins (pour la navigation ou les calculs de proximité).
 * Cette classe est utilisée pour déterminer quelles zones de la pièce sont libres,
 * occupées ou restreintes.
 */
public class Nodes {

    /** @brief Coordonnée X de la node dans la grille. */
    int x;
    /** @brief Coordonnée Y de la node dans la grille. */
    int y;
    /** @brief Indique si la zone (cellule) est disponible pour y placer un objet. */
    boolean zoneDisponible;
    /** @brief Indique si la zone (cellule) est actuellement occupée. */
    boolean occupe;
    /** @brief Liste des nodes voisines (utile pour certaines opérations spatiales). */
    List<Nodes> voisin;

    /**
     * @brief Constructeur d’une node (cellule) du quadrillage.
     * Initialise une case avec sa position et son état de disponibilité initial.
     * @param x Coordonnée X de la node.
     * @param y Coordonnée Y de la node.
     * @param zoneDisponible true si la cellule est accessible, false sinon.
     */
    public Nodes(int x, int y,  boolean zoneDisponible) {
        this.x = x;
        this.y = y;
        this.zoneDisponible = zoneDisponible;
        occupe = false;
        this.voisin = new ArrayList<>();
    }

    /**
     * @brief Retourne la coordonnée X de la node.
     * @return Coordonnée X.
     */
    public int  getX() {
        return x;
    }

    /**
     * @brief Met à jour la coordonnée X.
     * @param x Nouvelle coordonnée X.
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * @brief Retourne la coordonnée Y de la node.
     * @return Coordonnée Y.
     */
    public int  getY() {
        return y;
    }

    /**
     * @brief Met à jour la coordonnée Y.
     * @param y Nouvelle coordonnée Y.
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * @brief Modifie la disponibilité de la cellule.
     * @param zoneDisponible true si la zone peut être utilisée, false sinon.
     */
    public void setZoneDisponible(boolean zoneDisponible) {
        this.zoneDisponible = zoneDisponible;
    }

    /**
     * @brief Vérifie si la zone est disponible.
     * @return true si la zone est libre d’accès, false sinon.
     */
    public boolean isZoneDisponible() {
        return zoneDisponible;
    }

    /**
     * @brief Définit l’état d’occupation de la cellule.
     * @param espaceLibre true si la cellule est occupée, false sinon.
     */
    public void setOccupe(boolean espaceLibre) {
        this.occupe = espaceLibre;
    }

    /**
     * @brief Vérifie si la cellule est occupée.
     * @return true si la cellule contient un meuble, false sinon.
     */
    public boolean isOccupe() {
        return occupe;
    }

    /**
     * @brief Retourne la liste des nodes voisines.
     * Cette liste peut être utilisée pour les algorithmes de voisinage
     * (ex. détection de zones connectées, propagation, etc.).
     * @return Liste d’objets @ref Nodes représentant les voisins.
     */
    public List<Nodes> getVoisin() {
        return voisin;
    }

    /**
     * @brief Ajoute une node voisine à la liste des voisins.
     * @param voisin Objet @ref Nodes représentant une cellule voisine.
     */
    public void addVoisin(Nodes voisin) {
        this.voisin.add(voisin);
    }

}
