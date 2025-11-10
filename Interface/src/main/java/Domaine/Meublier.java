/**
 * @file Meublier.java
 * @brief Énumération représentant les différents types de meubles disponibles
 *        dans la salle de bain, avec leurs caractéristiques physiques et techniques.
 * Cette énumération centralise les propriétés des meubles pouvant être placés
 * dans le quadrillage : dimensions (largeur/longueur), caractère chauffant ou non,
 * et présence éventuelle d’un drain.
 * Chaque type de meuble possède des attributs fixes définis lors de son initialisation
 * et accessibles via des accesseurs publics.
 */
package Domaine;

/**
 * @enum Meublier
 * @brief Représente les meubles disponibles et leurs caractéristiques.
 *
 * Chaque valeur de l’énumération correspond à un type de meuble concret,
 * défini par ses dimensions (en cases du quadrillage) et ses propriétés :
 * - **chauffant** : indique si le meuble génère ou émet de la chaleur
 * - **drain** : indique si le meuble est relié à un système d’évacuation d’eau
 *
 * Cette énumération est utilisée dans la classe @ref ElementMobile pour instancier
 * des objets meubles placés dans la salle de bain.
 */
public enum Meublier {

    COMPTOIR(3,3, false, false),
    ARMOIRE(3,3, false, false),
    DOUCHE(3,3, false, true),
    TOLETTE(3,3, false, true),
    BAIN(3,3, false, true),
    LAVABO(3, 3, false, true),
    VANITE(3,3, false, true),
    SECHESERVIETTE(3,3, true, false),
    PLINTHE(3,3, true, false),
    CONVECTEUR(3,3,  true, false),
    CALORIFERE(3,3, true, false);

    /** @brief Largeur du meuble (en cases). */
    private final int width;
    /** @brief Longueur du meuble (en cases). */
    private final int length;
    /** @brief Indique si le meuble est chauffant. */
    private final boolean chauffant;
    /** @brief Indique si le meuble possède un drain. */
    private final boolean drain;

    /**
     * @brief Constructeur interne de l’énumération Meublier.
     * Initialise un type de meuble avec ses caractéristiques fixes.
     * @param width      Largeur du meuble (en nombre de cases).
     * @param length     Longueur du meuble (en nombre de cases).
     * @param chauffant  true si le meuble est chauffant, false sinon.
     * @param drain      true si le meuble est relié à un drain, false sinon.
     */
    Meublier(int width, int length, boolean chauffant, boolean drain) {
        this.width = width;
        this.length = length;
        this.chauffant = chauffant;
        this.drain = drain;
    }

    /**
     * @brief Retourne la largeur du meuble.
     * @return Largeur du meuble en nombre de cases.
     */
    public int getWidth() {
        return width;
    }

    /**
     * @brief Retourne la longueur du meuble.
     * @return Longueur du meuble en nombre de cases.
     */
    public int getLength() {
        return length;
    }

    /**
     * @brief Indique si le meuble est un élément chauffant.
     * @return true si le meuble est chauffant, false sinon.
     */
    public boolean getChauffant() {
        return chauffant;
    }

    /**
     * @brief Indique si le meuble possède un drain.
     * @return true si le meuble possède un drain, false sinon.
     */
    public boolean getDrain() {
        return drain;
    }
}
