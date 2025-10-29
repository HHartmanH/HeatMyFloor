/**
 * @file Meublier.enum
 * @brief Ce fichier comporte les différentes caractéristique des meubles pouvant être
 * placés dans le quadriller. Elle contient toutes les fonctions pertinentes aux meubles
 *
 * @author Loïck Marcil
 * @date 2025-10-29
 * @version 1.0
 */
package Domaine;

/**
 * @enum Meublier
 * @brief Représente les meubles et leur caractéristique sous forme d'énumération
 *
 * This class demonstrates how to use Doxygen for Java documentation
 */
public enum Meublier {
    PLACARD(3,3, false, false),
    ARMOIRE(3,3, false, false),
    DOUCHE(3,3, false, true),
    TOLETTE(3,3, false, true),
    BAIN(3,3, false, true),
    VANITE(3,3, false, true),
    SECHESERVIETTE(3,3, true, false),
    PLINTHE(3,3, true, false),
    CONVECTEUR(3,3,  true, false),
    CALORIFERE(3,3, true, false);

    private final int width;
    private final int height;
    private final boolean chauffant;
    private final boolean drain;

    /**
     * @brief Construire un meublier
     * @param width La largeur du meuble
     * @param height La longueur du meuble
     * @param chauffant Un boolean représentant si un meuble est chauffant
     * @param drain Un boolean représentant si un meuble a un drain
     */
    Meublier(int width, int height, boolean chauffant, boolean drain) {
        this.width = width;
        this.height = height;
        this.chauffant = chauffant;
        this.drain = drain;
    }

    /**
     * @brief Permet d'acccéder à la width du meuble
     * @return La largeur(width) du meuble
     */
    public int getWidth() {
        return width;
    }

    /**
     * @brief Permet d'acccéder à la height du meuble
     * @return La longueur(height) du meuble
     */
    public int getHeight() {
        return height;
    }

    /**
     * @brief Permet de connaitre l'état chauffant du meuble
     * @return Un boulean chauffant
     */
    public boolean isChauffant() {
        return chauffant;
    }

    /**
     * @brief Permet de connaitre si le drain à un drain
     * @return Un boolean drain
     */
    public boolean isDrain() {
        return drain;
    }
}
