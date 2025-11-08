/**
 * @file Controleur.java
 * @brief Classe contrôleur centrale gérant les interactions entre la vue (interface graphique)
 *        et le modèle (SalleDeBain, Meublier, ElementMobile).
 * Cette classe encapsule la logique principale de manipulation des meubles dans la salle de bain :
 * création de la pièce, ajout, suppression et déplacement des meubles.
 * Elle agit comme une couche d'abstraction entre la logique de la pièce et l'interface graphique.
 */
package Domaine;

public class Controleur {

    /**
     * @brief Instance courante de la salle de bain contrôlée.
     */
    private SalleDeBain PieceCree;

    /**
     * @brief Crée une nouvelle instance de salle de bain.
     * Cette méthode initialise une salle de bain avec une largeur et une longueur données,
     * et met à jour la référence interne du contrôleur.
     * @param width  Largeur de la salle de bain (en nombre de cases).
     * @param length Longueur de la salle de bain (en nombre de cases).
     * @return L'objet SalleDeBain nouvellement créé.
     */
    public SalleDeBain createSalleDeBain(int width, int length){
        PieceCree = new SalleDeBain(width, length);

        return PieceCree;
    }

    /**
     * @brief Ajoute un meuble dans la salle de bain.
     * Cette méthode instancie un nouvel objet @ref ElementMobile à la position spécifiée,
     * puis le place dans la salle via la méthode @ref SalleDeBain.placerMeuble().
     * @param positionX Coordonnée X du meuble (abscisse).
     * @param positionY Coordonnée Y du meuble (ordonnée).
     * @param meuble    Élément de l’énumération @ref Meublier représentant le meuble à placer.
     */
    public void ajouterMeuble(int positionX, int positionY, Meublier meuble){

        //Créer un objet point représentant la position
        Point position = new Point(positionX, positionY);

        //Créer un objet élément mobile
        ElementMobile meublePlace = new ElementMobile(position, meuble);

        //Ajouter le meuble
        PieceCree.placerMeuble(meublePlace);
    }

    /**
     * @brief Supprime un meuble existant de la salle de bain.
     * Cette méthode retire un objet @ref ElementMobile de la salle en appelant
     * @ref SalleDeBain.enleverMeuble().
     * @param meuble Objet @ref ElementMobile représentant le meuble à supprimer.
     */
    public void supprimerMeuble(ElementMobile meuble){
        PieceCree.enleverMeuble(meuble);
    }

    /**
     * @brief Déplace un meuble déjà existant dans la salle.
     * Cette méthode supprime temporairement le meuble de sa position actuelle,
     * modifie ses coordonnées, puis le replace dans la salle.
     * @param meuble    Objet @ref ElementMobile représentant le meuble à déplacer.
     * @param positionX Nouvelle position du meuble sur l'axe des abscisses.
     * @param positionY Nouvelle position du meuble sur l'axe des ordonnées.
     */
    public void deplacerMeuble(ElementMobile meuble, int positionX, int positionY){
        PieceCree.enleverMeuble(meuble);
        meuble.setPosition(positionX, positionY);
        PieceCree.placerMeuble(meuble);    }
}
