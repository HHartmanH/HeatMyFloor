/**
 * @file ThermostatDTO.java
 * @brief DTO pour représenter un thermostat depuis le domaine vers la couche GUI.
 *
 * Ce DTO encapsule uniquement la position du thermostat (taille implicite 1x1).
 */
package DomaineDTO;

import Domaine.Point;
import Domaine.Thermostat;

public class ThermostatDTO {
    /** Position du thermostat dans la salle (coordonnées grille). */
    private Point position;

    /**
     * @brief Constructeur à partir de l'objet domaine Thermostat.
     * @param thermostat l'objet Thermostat à convertir en DTO.
     */
    public ThermostatDTO(Thermostat thermostat) {
        this.position = thermostat.getPosition();
    }

    /**
     * @brief Retourne la position complète sous forme de Point.
     * @return un objet Point représentant la position du thermostat.
     */
    public Point getPosition() {
        return position;
    }

    /**
     * @brief Retourne la coordonnée X du thermostat.
     * @return un entier représentant la coordonnée X.
     */
    public int getPositionX() {
        return position.getPositionX();
    }

    /**
     * @brief Retourne la coordonnée Y du thermostat.
     * @return un entier représentant la coordonnée Y.
     */
    public int getPositionY() {
        return position.getPositionY();
    }
}
