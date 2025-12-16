/**
 * @file DrainDTO.java
 * @brief Implémente la classe DrainDTO
 * Cette classe permet d'initialiser un objet DrainDTO qui sera utiliser par le contrôleur
 * afin d'éviter les interactions directes avec le package Domaine
 */

package DomaineDTO;

import Domaine.Point;
import Domaine.Drain;

import java.util.UUID;

public class DrainDTO {

    public Point position;
    public int diametre;
    public String id;
    public boolean selectionne;
    public boolean isInMur;
    public String directionMur;


    /**
     * @brief Constructeur de la classe DrainDTO
     * @param drain l'objet Drain à convertir en DrainDTO
     */
    public DrainDTO(Drain drain) {
        this.position = drain.getPosition();
        this.diametre = drain.getDiametre();
        this.id=drain.getId();
        this.selectionne = drain.getSelectionne();
        this.isInMur = drain.getIsInMur();
        this.directionMur = drain.getDirectionMur();
    }

    /**
     * @brief Permet de recupérer l'identifiant du DrainDTO
     * @return l'identifiant du DrainDTO sous forme de String
     */
    public String getIdDTO() {
        return id;
    }

    /**
     * @brief Permet de récupérer la position du DrainDTO
     * @return un objet Point qui représente la position du DrainDTO
     */
    public Point getPosition(){
        return position;
    }

    /**
     * @brief Permet de récupérer la coordonnée X (abscisse) du DrainDTO
     * @return un entier représentant la coordonnée X (abscisse) du DrainDTO
     */
    public int getPositionDrainDTOX(){
        return getPosition().getPositionX();
    }

    /**
     * @brief Permet de récupérer la coordonnée Y (ordonnée) du DrainDTO
     * @return un entier représentant la coordonnée Y (ordonnée) du DrainDTO
     */
    public int getPositionDrainDTOY(){
        return getPosition().getPositionY();
    }


    /**
     * @brief Permet de récupérer le diamètre du DrainDTO
     * @return un entier qui correspond au diamètre du DrainDTO
     */
    public int getDiametreDTO(){
        return diametre;
    }

    public boolean isInMur(){
        return isInMur;
    }

    public void setSelectionne(boolean selectionne) { this.selectionne = selectionne; }
    public boolean getSelectionne() { return selectionne; }

    public String getDirectionMur() {
        return directionMur;
    }

    public void setDirectionMur(String directionMur) {
        this.directionMur = directionMur;
    }


}
