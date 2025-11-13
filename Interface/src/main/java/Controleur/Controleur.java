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
import DomaineDTO.MeubleDTO;
import DomaineDTO.NodesDTO;
import DomaineDTO.SalleDeBainDTO;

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
    private boolean nonChauffant = true;
    private boolean sansDrain = true;
    List<MeubleDTO> listeMeublesDTO;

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

    private MeubleDTO toDTO(ElementMobile m)
    {

        return new MeubleDTO(m);
    }
    private SalleDeBainDTO toDTO() {
        if (PieceCree == null) return null;
        listeMeublesDTO = PieceCree.getMeubles().stream().map(this::toDTO).toList();
        return new SalleDeBainDTO(PieceCree.getWidth(), PieceCree.getLength());
    }

    public SalleDeBainDTO getSalleDeBain()
    {
        return toDTO();
    }
     public List<MeubleDTO>  getListeMeubleDTO()
     {
         return (PieceCree == null)
                 ? List.of()
                 : PieceCree.getMeubles().stream().map(this::toDTO).toList();
     }
    /**
     * @brief Ajoute un meuble dans la salle de bain.
     * Cette méthode instancie un nouvel objet @ref ElementMobile à la position spécifiée,
     * puis le place dans la salle via la méthode @ref SalleDeBain.placerMeuble().
     * @param positionX Coordonnée X du meuble (abscisse).
     * @param positionY Coordonnée Y du meuble (ordonnée).
     * @param  nom correspondant a Élément de l’énumération @ref Meublier représentant le meuble à placer.
     *              correspondant a la latgeur du meuble;
     *             correspondant a la longueur du meuble;
     */
    public boolean ajouterMeuble(String nom,int positionX, int positionY,int widht, int length)
    {
        //Créer un objet point représentant la position
        Point position = new Point(positionX, positionY);

        for (Meublier m : Meublier.values()) {
            if (m.name().equalsIgnoreCase(nom)) {
                meublier = m;

                break;
            }
        }
        //Créer un objet élément mobile
        ElementMobile meublePlace = new ElementMobile(position, meublier, widht, length);

        //Ajouter le meuble
        try {
            boolean ok = PieceCree.placerMeuble(meublePlace);
            notifier();
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private ElementMobile findMeuble(String id_meuble)
    {

        for(ElementMobile e : PieceCree.getMeubles())
        {
            if (e.getId().equals(id_meuble)) { element=e;}
        }
        return element;
    }

    /**
     * @brief Supprime un meuble existant de la salle de bain.
     * Cette méthode retire un objet @ref ElementMobile de la salle en appelant
     * @ref SalleDeBain.enleverMeuble().
     * @param id_meuble Objet @ref ElementMobile représentant le meuble à supprimer.
     */
    public boolean supprimerMeuble(String id_meuble)
    {
        element =  findMeuble(id_meuble);
        boolean ok =PieceCree.enleverMeuble(element);
        if(ok) notifier();
        return ok;
    }

    /**
     * @brief Déplace un meuble déjà existant dans la salle.
     * Cette méthode supprime temporairement le meuble de sa position actuelle,
     * modifie ses coordonnées, puis le replace dans la salle.
     * @param id_meuble    Objet @ref ElementMobile représentant le meuble à déplacer.
     * @param positionX Nouvelle position du meuble sur l'axe des abscisses.
     * @param positionY Nouvelle position du meuble sur l'axe des ordonnées.
     */
    public boolean deplacerMeuble(String id_meuble, int positionX, int positionY)
    {
        element =  findMeuble(id_meuble);
        boolean ok = PieceCree.modifierPositionMeuble(element, positionX, positionY);
        if(ok) notifier();
        return ok;
    }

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

    public boolean redimensionnerSalleDeBain(int newWidth, int newLength)
    {
       boolean ok= PieceCree.redimensionner(newWidth, newLength);
       if(ok) notifier();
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

//    private boolean checkSalle() {
//        return salle != null;
//    }

}
