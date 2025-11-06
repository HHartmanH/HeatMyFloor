package Domaine;

import Domaine.Meublier;

public class elementMobile {

    private Point position;
    private Meublier meuble;

    /**
     * @brief Constructeur de la classe elementMobile
     * @param position un objet de la classe point qui représente la position
     * @param meuble un objet de la classe meuble qui représente le meuble choisi
     */
    public  elementMobile(Point position, Meublier meuble) {
        this.position = position = null;
        this.meuble = meuble;
    }

    /**
     * @brief Permet d'acccéder à la position de l'élément mobile
     * @return La position de l'élément mobile
     */
    public Point getPosition() {
        return position;
    }

    /**
     * @brief Permet d'acccéder au nom du meuble
     * @return Le nom du meuble
     */
    public Meublier getMeuble() {
        return meuble;
    }

    /**
     * @brief Permet d'acccéder à la width du meuble
     * @return La largeur(width) du meuble
     */
    public int getWidth() {
        return meuble.getWidth();
    }

    /**
     * @brief Permet d'acccéder à la width du meuble
     * @return La longeur(length) du meuble
     */
    public int getLength() {
        return meuble.getLength();
    }

    /**
     * @brief Permet de savoir si le meuble possède un drain ou non
     * @return un booléen qui représente le statut du meuble (avec ou sans drain)
     */
    public boolean isDrain(){
        return meuble.getDrain();
    }

    /**
     * @brief Permet de savoir si le meuble est chauffant ou non
     * @return un booléen qui représente le statut du meuble (chauffant ou non)
     */
    public boolean isChauffant(){
        return meuble.getChauffant();
    }
    /**
     * @brief Permet de modifier la position de l'élément mobile
     * @param positionX un entier qui représente la position sur l'axe des abscisses
     * @param positionY un entier qui représente la position sur l'axe des ordonnées
     */
    public void setPosition(int positionX, int positionY){
        this.position =  new Point(positionX, positionY);
    }

    /**
     * @brief Permet d'afficher les informations sur la position des meubles dans la console
     */
    public void showInfoMeuble(){

        System.out.println("Meuble : " + getMeuble() +
                ", position : (" + position.getPositionX() + "," + position.getPositionY() + ")");

    }
}
