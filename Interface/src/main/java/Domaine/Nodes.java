/**
 * @file Nodes.enum
 * @brief Ce fichier instancie les points(nodes) sur la forme d'un quadriller pour
 * permettre la localisation spatiale dans une forme donnée.
 *
 * @author Loïck Marcil
 * @date 2025-10-28
 * @version 1.0
 */
package Domaine;

import java.util.ArrayList;
import java.util.List;


/**
 * @class Meublier
 * @brief Représente les points(nodes) de la zone quadrillée
 *
 * ### Méthodes de la classe
 * {@link #isZoneDisponible()} : Retourne un boolean pour si la zone est disponible
 * {@link #setOccupe(boolean)} : Met à jour l'espace occupée
 * {@link #isOccupe()} : Retourne un boolean pour si la zone est occupée
 *
 */
public class Nodes {
    int x;
    int y;
    boolean zoneDisponible;
    boolean occupe;
    List<Nodes> voisin;

    /**
     * @brief Construire une node
     * @param x La position x
     * @param y La position y
     * @param zoneDisponible Un boolean représentant si la node est disponible
     */
    public Nodes(int x, int y,  boolean zoneDisponible) {
        this.x = x;
        this.y = y;
        this.zoneDisponible = zoneDisponible;
        occupe = false;
        this.voisin = new ArrayList<>();
    }

    /**
     * @brief Permet d'accéder à la position x d'une node.
     * @return La position x
     */
    public int  getX() {
        return x;
    }

    /**
     * @brief Mise à jour de la position x.
     * @param x la position x
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * @brief Permet d'accéder à la position y d'une node.
     * @return La position y
     */
    public int  getY() {
        return y;
    }

    /**
     * @brief Mise à jour de la position y.
     * @param y la position y
     */
    public void setY(int y) {
        this.y = y;
    }

    public void setZoneDisponible(boolean zoneDisponible) {
        this.zoneDisponible = zoneDisponible;
    }

    /**
     * @brief Mise à jour de l'espace occupéee.
     * @return L'état de la zone disponible
     */
    public boolean isZoneDisponible() {
        return zoneDisponible;
    }

    /**
     * @brief Mise à jour de l'espace occupéee.
     * @param espaceLibre L'espace libre.
     */
    public void setOccupe(boolean espaceLibre) {
        this.occupe = espaceLibre;
    }

    /**
     * @brief Mise à jour de l'espace occupéee.
     * @return L'état occupé
     */
    public boolean isOccupe() {
        return occupe;
    }

    /**
     * @brief Permet d'aller chercher dans une list de voisin
     * @return La liste des voisins dee la node
     */
    public List<Nodes> getVoisin() {
        return voisin;
    }

    /**
     * @brief Ajoute un voisin à la node.
     * @param voisin un objet Nodes, voisin de la node
     */
    public void addVoisin(Nodes voisin) {
        this.voisin.add(voisin);
    }

}
