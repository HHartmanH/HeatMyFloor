package Domaine;

public class Controleur {

    private SalleDeBain PieceCree;

    /**
     * @brief Permet au contrôleur de créer une SalleDeBain
     * @param width un entier qui représente la largeur de la salle de bain
     * @param length un entier qui représente la longeur de la salle de bain
     */
    public SalleDeBain createSalleDeBain(int width, int length){
        PieceCree = new SalleDeBain(width, length);

        return PieceCree;
    }

    /**
     * @brief Permet l'ajout d'un meuble à la salle de Bain
     * @param positionX un entier indiquant la position du meuble selon l'axe des abscisses dans la piece
     * @param positionY un entier indiquant la position du meuble selon l'axe des ordonnées dans la piece
     * @param meuble un objet de l'enum Meublier qui représente le meuble à ajouter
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
     * @brief Premet la suppression d'un meuble
     * @param meuble un objet ElementMobile qui représente le meuble à supprimer
     */
    public void supprimerMeuble(ElementMobile meuble){
        PieceCree.enleverMeuble(meuble);
    }

    /**
     * @brief Permet de déplacer un meuble qui est déjà placé dans la piece
     * @param meuble un objet ElementMobile qui représente le meuble à supprimer
     * @param positionX un entier indiquant la nouvelle position du meuble selon l'axe des abscisses dans la piece
     * @param positionY un entier indiquant la nouvelle position du meuble selon l'axe des ordonnées dans la piece
     */
    public void deplacerMeuble(ElementMobile meuble, int positionX, int positionY){
        PieceCree.enleverMeuble(meuble);
        meuble.setPosition(positionX, positionY);
        PieceCree.placerMeuble(meuble);    }
}
