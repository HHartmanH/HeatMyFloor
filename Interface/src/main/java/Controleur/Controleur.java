/**
 * @file Controleur.java
 * @brief Classe contrôleur centrale gérant les interactions entre la vue (interface graphique)
 *        et le modèle (SalleDeBain, Meublier, ElementMobile).
 * Cette classe encapsule la logique principale de manipulation des meubles dans la salle de bain :
 * création de la pièce, ajout, suppression et déplacement des meubles.
 * Elle agit comme une couche d'abstraction entre la logique de la pièce et l'interface graphique.
 */
package Controleur;

import Domaine.*;
import DomaineDTO.DrainDTO;
import DomaineDTO.MeubleDTO;
import DomaineDTO.NodesDTO;
import DomaineDTO.SalleDeBainDTO;
import Domaine.Thermostat;
import DomaineDTO.ThermostatDTO;

import java.util.ArrayList;
import java.util.List;

public class Controleur {

    private final List<Runnable> listeners = new ArrayList<>();
    /**
     * @brief Instance courante de la salle de bain contrôlée.
     */
    private SalleDeBain PieceCree;
    private  Meublier meublier;
    private ElementMobile element;
    private Drain drain;
    private Drain drainPlace;
    private Thermostat thermostat;
    private boolean nonChauffant = true;
    private boolean sansDrain = true;
    private List<MeubleDTO> listeMeublesDTO;
    private List<DrainDTO> listeDrainDTO;


    /**
     * @brief Crée une nouvelle instance de salle de bain.
     * Cette méthode initialise une salle de bain avec une largeur et une longueur données,
     * et met à jour la référence interne du contrôleur.
     * @param width  Largeur de la salle de bain (en nombre de cases).
     * @param length Longueur de la salle de bain (en nombre de cases).
     * @return L'objet SalleDeBain nouvellement créé.
     */
    public void createSalleDeBain(int width, int length) {
        this.PieceCree = new SalleDeBain(width, length);
        notifier();
    }

    /** Convertiseurs d'objets du domaine en DTO de sortie*/
    private MeubleDTO toDTO(ElementMobile m) {
        return new MeubleDTO(m);
    }
    private DrainDTO toDTO(Drain d){
        return new DrainDTO(d);
    }
    private SalleDeBainDTO toDTO() {
        if (PieceCree == null) return null;
        listeMeublesDTO = PieceCree.getMeubles().stream().map(this::toDTO).toList();
        listeDrainDTO = PieceCree.getDrains().stream().map(this::toDTO).toList();
        return new SalleDeBainDTO(PieceCree.getWidth(), PieceCree.getLength());
    }


    /**
     * @brief Permet de récupérer l'objet SalleDeBain du DTO
     * @return L'objet SalleDeBain en DTO
     */
    public SalleDeBainDTO getSalleDeBain() {
        return toDTO();
    }

    /**
     * @brief Permet de récupérer la liste des meubles présents à partir du DTO
     * @return la liste des meubles présents sous forme de MeubleDTO
     */
    public List<MeubleDTO>  getListeMeubleDTO() {
         return (PieceCree == null)
                 ? List.of()
                 : PieceCree.getMeubles().stream().map(this::toDTO).toList();
    }

    /**
     * @brief Permet de récupérer la liste des drains présents à partir du DTO
     * @return la liste des drains présents sous forme de DrainDTO
     */
    public List<DrainDTO> getListeDrainDTO() {
        return (PieceCree == null)
                ? List.of()
                : PieceCree.getDrains().stream().map(this::toDTO).toList();
    }

    /**
     * @brief Permet de récupérer le thermostat sous forme de DTO.
     * @return Un ThermostatDTO ou null s'il n'y a pas de thermostat dans la salle.
     */
    public ThermostatDTO getThermostatDTO() {
        if (PieceCree == null) return null;
        Thermostat t = PieceCree.getThermostat();
        if (t == null) return null;
        return new ThermostatDTO(t);
    }


    /**
     * @brief Ajoute un meuble dans la salle de bain.
     * Cette méthode instancie un nouvel objet @ref ElementMobile à la position spécifiée,
     * puis le place dans la salle via la méthode @ref SalleDeBain.placerMeuble().
     * @param positionX Coordonnée X du meuble (abscisse).
     * @param positionY Coordonnée Y du meuble (ordonnée).
     * @param  nom correspondant a Élément de l’énumération Meublier représentant le meuble à placer.
     * @param width correspondant a la largeur du meuble;
     * @param length correspondant a la longueur du meuble;
     */
    public boolean ajouterMeuble(String nom, int positionX, int positionY,int width, int length) {
        Point position = new Point(positionX, positionY);

        for (Meublier m : Meublier.values()) {
            if (m.name().equalsIgnoreCase(nom)) {
                meublier = m;
                break;
            }
        }

        ElementMobile meublePlace = new ElementMobile(position, meublier, width, length);

        try {
            boolean ok = PieceCree.placerMeuble(meublePlace);
            if (ok) {
                notifier();
                return true;
            }
            else{
                return false;
            }
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * @brief Permet de rajouter des meubles avec drain dans la salle de baion
     * @param nom un String représentant le nom du meuble à ajouter
     * @param positionX Coordonnée X du meuble et du drain (abscisse).
     * @param positionY Coordonnée Y du meuble et du drain (ordonnée).
     * @param width un entier correspondant à la largeur du meuble
     * @param length un entier correspondant à la longeur du meuble
     * @param diametre un entier correspondant au diametre du drain
     * @return un booléen indiquant si le meuble ET le drain ont été ajoutés
     */
    public boolean ajouterMeubleDrain(String nom, int positionX, int positionY, int width, int length, int diametre){

        Point position = new Point(positionX, positionY);

        for (Meublier m : Meublier.values()) {
            if (m.name().equalsIgnoreCase(nom)) {
                meublier = m;
                break;
            }
        }

        ElementMobile meublePlace = new ElementMobile(position, meublier, width, length);
        meublePlace.setIsDrain(true);
         drainPlace = new Drain(position, diametre);
            meublePlace.setDrain(drainPlace);

        try{
            boolean meubleDrain = PieceCree.placerMeubleDrain(drainPlace, meublePlace);
            if (meubleDrain) {
                notifier();
                return true;
            }
            else{
                return false;
            }
        } catch (IllegalArgumentException ex) {
            return false;
        }

    }

    /**
     * @brief Ajoute un thermostat de taille 1x1 dans la salle de bain.
     * Il ne peut y avoir qu'un seul thermostat dans la pièce.
     * @param positionX Coordonnée X du thermostat.
     * @param positionY Coordonnée Y du thermostat.
     * @return true si le placement a réussi, false sinon.
     */
    public boolean ajouterThermostat(int positionX, int positionY) {
        if (PieceCree == null) return false;

        Thermostat t = new Thermostat(new Point(positionX, positionY));
        boolean ok = PieceCree.placerThermostat(t);

        if (ok) {
            this.thermostat = t;
            notifier();
        }
        return ok;
    }


    /**
     * @brief Permet de trouver un meuble dans la liste des meubles placés
     * @param id_meuble un String représentant l'identifiant unique possédé par le meuble recherché
     * @return un objet ElementMobile qui représente le meuble recherché
     */
    private ElementMobile findMeuble(String id_meuble) {

        for(ElementMobile e : PieceCree.getMeubles())
        {
            if (e.getId().equals(id_meuble)){
                element=e;
                break;
            }
            else{
                element = null;
            }
        }
        return element;
    }

    /**
     * @brief Permet de trouver un drain dans la liste des drain placés
     * @param id_drain un String représentant l'identifiant unique possédé par le meuble recherché
     * @return un objet Drain qui représente le drain recherché
     */
    private Drain findDrain(String id_drain) {

        for (Drain d : PieceCree.getDrains()){
            if (d.getId().equals(id_drain)){
                drain=d;
                break;
            }
            else{
                drain = null;
            }
        }
        return drain;
    }

    /**
     * @brief Supprime un meuble ainsi que son drain de la salle de bain
     * @param id_meuble un String indiquant l'identifiant du meuble
     * @param id_drain  un String indiquant l'identifiant du drain à supprimer
     * @return Un boolean indiquant si la suppression a été effectuée avec succès ou non
     */
    public boolean supprimerMeubleDrain(String id_meuble, String id_drain) {
        element = findMeuble(id_meuble);
        drain = findDrain(id_drain);
        boolean ok = false;
        if (drain == null){
            ok = PieceCree.enleverMeuble(element);
        }
        else{
            ok = PieceCree.enleverMeubleDrain(element, drain);
        }
        if (ok) notifier();
        return ok;
    }


//    /**
//     * @brief Déplace un meuble déjà existant dans la salle.
//     * Cette méthode supprime temporairement le meuble de sa position actuelle,
//     * modifie ses coordonnées, puis le replace dans la salle.
//     * @param id_meuble    Objet @ref ElementMobile représentant le meuble à déplacer.
//     * @param positionX Nouvelle position du meuble sur l'axe des abscisses.
//     * @param positionY Nouvelle position du meuble sur l'axe des ordonnées.
//     */

//    public boolean deplacerMeuble(String idMeuble, int newX, int newY) {
//        ElementMobile m = findMeuble(idMeuble);
//        if (m == null) return false;
//
//        // État courant du meuble
//        int oldX = m.getPosition().getPositionX();
//        int oldY = m.getPosition().getPositionY();
//        int w    = m.getWidth();
//        int h    = m.getLength();
//        final int bufferMeuble = 3;
//
//        // Drain lié (si présent)
//        Drain d = m.getDrain();
//        int oldDx = 0, oldDy = 0, dSize = 0, bufferDrain = 0;
//        if (m.isDrain()) {
//
//
//            if (d == null) return false;
//            oldDx = d.getPositionX();
//            oldDy = d.getPositionY();
//            dSize = d.getDiametre();
//            bufferDrain = d.getBuffer(); // 10" si toilette, sinon défaut
//        }
//
//        // 1) CLEAR anciennes empreintes (anti-fantômes)
//        if (d != null) PieceCree.clearOccupeZone(oldDx, oldDy, dSize, dSize, bufferDrain);
//        PieceCree.clearOccupeZone(oldX, oldY, w, h, bufferMeuble);
//
//        // 2) Calcul de la translation du drain (il suit le meuble)
//        int dx = newX - oldX;
//        int dy = newY - oldY;
//        int newDx = (d != null) ? oldDx + dx : 0;
//        int newDy = (d != null) ? oldDy + dy : 0;
//
//        // 3) TEST zones libres (meuble puis drain)
//        if (!PieceCree.zoneLibre(newX, newY, w, h, bufferMeuble)) {
//            // rollback
//            PieceCree.setOccupeZone(oldX, oldY, w, h, true, bufferMeuble);
//            if (d != null) PieceCree.setOccupeZone(oldDx, oldDy, dSize, dSize, true, bufferDrain);
//            return false;
//        }
//        if (d != null && !PieceCree.zoneLibre(newDx, newDy, dSize, dSize, bufferDrain)) {
//            // rollback
//            PieceCree.setOccupeZone(oldX, oldY, w, h, true, bufferMeuble);
//            PieceCree.setOccupeZone(oldDx, oldDy, dSize, dSize, true, bufferDrain);
//            return false;
//        }
//
//        // 4) Appliquer la nouvelle position (pas d'écriture grille ici)
//        PieceCree.modifierPositionMeuble(m, newX, newY);
//        if (d != null) d.setPosition(newDx, newDy);
//
//        // 5) Ré-occuper aux nouvelles coordonnées (drain puis meuble)
//        if (d != null) PieceCree.setOccupeZone(newDx, newDy, dSize, dSize, true, bufferDrain);
//        PieceCree.setOccupeZone(newX, newY, w, h, true, bufferMeuble);
//
//        notifier();
//        return true;
//    }
//
    public boolean deplacerMeuble(String idMeuble, int newX, int newY) {
        ElementMobile m = findMeuble(idMeuble);
        if (m == null) return false;

        boolean ok = PieceCree.modifierPositionMeuble(m, newX, newY);
        if (ok) notifier();
        return ok;
    }


    /**
     * @brief Permet de modifier les dimensions d'un meuble
     * @param id_meuble un string indiquant le nom du meuble
     * @param newWidth un entier indiquant la nouvelle largeur du meuble
     * @param newLength un entier indiquant la nouvelle longeur du meuble
     * @return Un booléen indiquant si le meuble a bine été redimensionné ou non
     */
    public boolean redimensionnerMeuble(String id_meuble, int newWidth, int newLength)
    {
        for(ElementMobile e : PieceCree.getMeubles())
        {
            if (e.getId().equals(id_meuble)) { element=e;}
        }
        boolean ok = PieceCree.modifierTailleMeuble(element, newWidth, newLength);
        if(ok) notifier();
        return ok;
    }

    /**
     * @brief Permet de modifier les dimensions de la salle de bain
     * @param newWidth un entier indiquant la nouvelle largeur de la salle de bain
     * @param newLength un entier indiquant la nouvelle longeur de la salle de bain
     * @return un booléen indiquant si la redimension s'est effectuée avec succès
     */
    public boolean redimensionnerSalleDeBain(int newWidth, int newLength) {
       boolean ok= PieceCree.redimensionnerSalle(newWidth, newLength);
       if(ok) notifier();
       return ok;
    }

    /**
     * @brief Permet de placer un drain dans la salle de bain
     * @param positionX un entier représentant la coordonnée X du meuble (abscisse).
     * @param positionY un entier représentant la coordonnée Y du meuble (ordonnée).
     * @param diametre un entier représentant le diametre du drain
     * @return un booléen indiquant si le drain a été placé avec succès ou non
     */
    /*
    public boolean placerDrain(int positionX, int positionY, int diametre) {

        Point positionDrain = new Point(positionX, positionY);

        Drain drainPlace = new Drain(positionDrain, diametre);

        boolean ok = PieceCree.placerDrain(drainPlace);
        if(ok) notifier();
        return ok;
    }
    */

    /**
     * @brief Permet de déplacer un drain qui se trouve déjà dans la salle de bain
     * @param idDrain un String qui représente l'identifiant du drain
     * @param newPositionX un entier représentant la coordonnée X du meuble (abscisse).
     * @param newPositionY un entier représentant la coordonnée Y du meuble (ordonnée).
     * @return un boolean indiquant si le drain a été déplacé avec succès ou non
     */
    public boolean deplacerDrain(String idDrain, int newPositionX, int newPositionY) {

        Drain drainDeplace = findDrain(idDrain);

        boolean ok = PieceCree.modifierPositionDrain(drainDeplace, newPositionX, newPositionY);
        if (ok) notifier();
        return ok;
    }

    /**
     * @brief Permet de modifier la taille d'un drain déjà placé
     * @param idDrain un String représentant l'identifiant unique du drain à modifier
     * @param newDiam un entier représentant le nouveau diamètre du drain
     * @return un boolean indiquant si le drain a bien été redimensionné
     */
    public boolean ModifierTailleDrain(String idDrain, int newDiam){

        Drain drainModif = findDrain(idDrain);

        boolean ok = PieceCree.ModifierTailleDrain(drainModif, newDiam);
        if (ok) notifier();
        return ok;
    }

    /**
     * @brief Déplace le thermostat s'il existe.
     * @param newX Nouvelle coordonnée X.
     * @param newY Nouvelle coordonnée Y.
     * @return true si le déplacement a réussi, false sinon.
     */
    public boolean deplacerThermostat(int newX, int newY) {
        if (PieceCree == null) return false;
        if (PieceCree.getThermostat() == null) return false;

        boolean ok = PieceCree.modifierPositionThermostat(newX, newY);
        if (ok) notifier();
        return ok;
    }

    /**
     * @brief Supprime le thermostat présent dans la salle, s'il existe.
     * @return true si la suppression a réussi, false sinon.
     */
    public boolean supprimerThermostat() {
        if (PieceCree == null) return false;
        if (PieceCree.getThermostat() == null) return false;

        boolean ok = PieceCree.enleverThermostat();
        if (ok) {
            this.thermostat = null;
            notifier();
        }
        return ok;
    }

    /** --------- Listeners vue --------- */
    public void onChange(Runnable listener) {
        listeners.add(listener);
    }

    private void notifier() {
        for (Runnable r : listeners) r.run();
    }

    public NodesDTO getNode(int x, int y)
    {
//
        return new NodesDTO(PieceCree.getNode(x, y));
    }

    public boolean redimensionnerDrain(String id_drain , int diametreDrain)
    {
        for(Drain d : PieceCree.getDrains())
        {
            if (d.getId().equals(id_drain)) { drainPlace=d;}
        }
        boolean ok = PieceCree.ModifierTailleDrain(drainPlace, diametreDrain);
        if(ok) notifier();
        return ok;
    }

//    private boolean checkSalle() {
//        return salle != null;
//    }

}
