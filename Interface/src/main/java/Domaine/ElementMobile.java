/**
 * @file ElementMobile.java
 * @brief Classe représentant un meuble mobile placé dans la salle de bain.
 * Cette classe encapsule les caractéristiques d’un meuble (type, position, taille, options).
 * Elle permet d’ajuster dynamiquement sa position, sa taille (personnalisée ou par défaut),
 * ainsi que de vérifier certaines propriétés (présence de drain, élément chauffant, etc.).
 */
package Domaine;

import java.util.UUID;

public class ElementMobile {
    // @brief Position actuelle du meuble dans la salle (coordonnées x, y). */
    private Point position;
    private Meublier meuble;
    private Integer meublewidth = null;
    private Integer meubleLength = null;
    private final String id = UUID.randomUUID().toString();
    private boolean isDrain = false;
    private boolean isChauffant = false;
    private boolean isThermostat = false;
    private boolean selectionne;
    private Drain drain;

    /**
     * @brief Constructeur de la classe ElementMobile.
     * Crée un meuble mobile à une position donnée avec un type de meuble spécifique.
     * @param position Objet de la classe @ref Point représentant la position initiale du meuble.
     * @param meuble   Élément de l’énumération @ref Meublier représentant le meuble choisi.
     */
    public ElementMobile(Point position, Meublier meuble, int meublewidth, int meubleLength) {
        this.position = position;
        this.meuble = meuble;
        this.meublewidth = meublewidth;
        this.meubleLength = meubleLength;
    }

    /**
     * @brief Retourne la position actuelle du meuble.
     * @return Objet @ref Point correspondant à la position (x, y) du meuble.
     */
    public Point getPosition() {
        return position;
    }

    /**
     * @brief Retourne le type du meuble.
     * @return Objet @ref Meublier représentant le type du meuble (ex. DOUCHE, BAIN, etc.).
     */
   public Meublier getMeublier() {
        return meuble;
    }

    /**
     * @brief Obtient la largeur effective du meuble.
     * Si une largeur personnalisée est définie (via @ref setCustomSize), elle est utilisée.
     * Sinon, la largeur par défaut du type de meuble (définie dans @ref Meublier) est retournée.
     * @return Largeur du meuble en nombre de cases.
     */
    public int getWidth() {
        return meublewidth;
    }

    /**
     * @brief Obtient la longueur effective du meuble.
     * Si une longueur personnalisée est définie (via @ref setCustomSize), elle est utilisée.
     * Sinon, la longueur par défaut du type de meuble (définie dans @ref Meublier) est retournée.
     * @return Longueur du meuble en nombre de cases.
     */
    public int getLength() {
        return meubleLength;
    }

    /**
     * @brief Définit une nouvelle taille personnalisée pour le meuble.
     * Cette méthode permet de modifier dynamiquement la largeur et la longueur du meuble,
     * indépendamment des valeurs définies dans @ref Meublier.
     * @param w Nouvelle largeur du meuble (en nombre de cases).
     * @param l Nouvelle longueur du meuble (en nombre de cases).
     */
    public void setCustomSize(int w, int l) {
        this.meublewidth = w;
        this.meubleLength = l;
    }

    /**
     * @brief Réinitialise la taille du meuble à ses dimensions par défaut.
     */
    public void clearCustomSize() {
        this.meublewidth = null;
        this.meubleLength = null;
    }

    /**
     * @brief Indique si le meuble possède un drain.
     * @return true si le meuble comporte un drain, false sinon.
     */
    public boolean isDrain(){
        return isDrain;
    }

    /**
     * @brief Indique si le meuble est un élément chauffant.
     * @return true si le meuble est chauffant, false sinon.
     */
    public boolean isChauffant(){
        return isChauffant;
    }

    /**
     * @brief Indique si le meuble est un thermostat ou non
     * @return true si le meuble est un thermostat, false sinon
     */
    public boolean isThermostat(){
        return isThermostat;
    }

    /**
     * @brief Met à jour la position du meuble.
     * Cette méthode remplace la position actuelle par une nouvelle instance de @ref Point.
     * @param positionX Nouvelle coordonnée X (abscisse).
     * @param positionY Nouvelle coordonnée Y (ordonnée).
     */
    public void setPosition(int positionX, int positionY){
        this.position =  new Point(positionX, positionY);
    }

    /**
     * @brief Permet d'afficher les informations sur la position des meubles dans la console
     */
    public void showInfoMeuble(){

        System.out.println("Meuble : " + meuble +
                ", position : (" + position.getPositionX() + "," + position.getPositionY() + ")");

    }
    public String getId()  { return id; }

    /**
     * @brief Getter de la variable selectionne
     * @return Retourne l'état du boolean de la variable selectionne
     */
    public boolean getSelectionne() { return selectionne; }

    /**
     * @brief Donne un valeur boolean à la variable selectionne
     * @param selectionne Un boolean représentant l'état selectionne
     */
    public void setSelectionne(boolean selectionne) { this.selectionne = selectionne; }

    public void setIsDrain(boolean isDrain) { this.isDrain = isDrain; }

    public  void setIsChauffant(boolean isChauffant) {this.isChauffant = isChauffant;}

    public void setIsThermostat(boolean isThermostat) {this.isThermostat = isThermostat; }

    public Drain getDrain(){return drain;}
    public void setDrain (Drain d){this.drain = d;}
}
