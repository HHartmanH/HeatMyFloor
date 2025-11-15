/**
 * @file SalleDeBain.java
 * @brief Représente la salle de bain sous forme d’une grille bidimensionnelle.
 *
 * Cette classe modélise une salle de bain composée d’un quadrillage de cellules (@ref Nodes)
 * où peuvent être placés, déplacés et retirés des meubles (@ref ElementMobile).
 *
 * Chaque cellule peut être libre, occupée ou restreinte.
 * La classe gère :
 * - la création et l’initialisation de la grille ;
 * - la vérification de disponibilité d’espace ;
 * - la gestion de la position et de la taille des meubles ;
 * - la redimension de la salle de bain avec préservation du contenu.
 */
package Domaine;

import java.util.ArrayList;
import java.util.List;

/**
 * @class SalleDeBain
 * @brief Modélise une salle de bain représentée par une grille de @ref Nodes.
 * Cette classe contient l’ensemble des fonctionnalités nécessaires à la gestion
 * d’une pièce quadrillée, incluant :
 * - la création de la grille ;
 * - le placement et le retrait des meubles ;
 * - la vérification de l’espace disponible avant placement ;
 * - la modification dynamique des dimensions de la salle.
 */
public class SalleDeBain {

    /** @brief Largeur de la salle de bain (nombre de cellules sur l’axe X). */
    private int width;
    /** @brief Longueur de la salle de bain (nombre de cellules sur l’axe Y). */
    private int length;

    final int buffer = 3;

    /** @brief Grille de nodes représentant la salle de bain. */
    private Nodes[][] grid;
    /** @brief Liste des meubles présents dans la salle. */
    private List<ElementMobile> meubles;

    /**
     * @brief Constructeur principal de la salle de bain.
     * Initialise la salle avec une grille vide de dimensions données.
     * @param width  Largeur de la salle (en cellules).
     * @param length Longueur de la salle (en cellules).
     */
    public SalleDeBain(int width, int length) {
        this.width = width;
        this.length = length;
        this.grid = new Nodes[width][length];
        this.meubles = new ArrayList<>();
        initGrid();
    }

    /**
     * @brief Initialise la grille de nodes.
     * Chaque cellule est marquée comme disponible par défaut.
     */
    private void initGrid() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < length; y++) {
                grid[x][y] = new Nodes(x, y, true);
            }
        }
    }

    /**
     * @brief Retourne la node correspondant aux coordonnées spécifiées.
     * @param x Position sur l’axe des abscisses.
     * @param y Position sur l’axe des ordonnées.
     * @return L’objet @ref Nodes correspondant ou `null` si hors limite.
     */
    public Nodes getNode(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= length) {
            return null;
        }
        return grid[x][y];
    }

    /**
     * @brief Vérifie si une zone est interdite à l’utilisation.
     * @param x Coordonnée X.
     * @param y Coordonnée Y.
     * @return false (fonction prête à être étendue ultérieurement).
     */
    public boolean estZoneInterdite(int x, int y) {
        return false;
    }

    /** @brief Retourne la largeur de la salle (en cellules). */
    public int getWidth() {
        return width;
    }

    /** @brief Retourne la longueur de la salle (en cellules). */
    public int getLength() {
        return length;
    }

    /**
     * @brief Vérifie si une node donnée est disponible.
     * @param x Coordonnée X.
     * @param y Coordonnée Y.
     * @return true si la node n’est pas occupée et est disponible.
     */
    public boolean nodeDisponible(int x, int y) {
        Nodes node = getNode(x, y);
        return node != null && !node.isOccupe() && node.isZoneDisponible();
    }

    /**
     * @brief Retourne la liste des meubles actuellement présents dans la salle.
     * @return Une liste d’objets @ref ElementMobile.
     */
    public List<ElementMobile> getMeubles() {
        return meubles;
    }

    /**
     * @brief Vérifie si une zone rectangulaire est libre d’occupation.
     * @param x Coordonnée X de départ.
     * @param y Coordonnée Y de départ.
     * @param w Largeur de la zone.
     * @param l Longueur de la zone.
     * @return true si toutes les nodes sont disponibles.
     */
    private boolean zoneLibre(int x, int y, int w, int l, int buffer) {
        int startX = Math.max(0, x-buffer);
        int startY = Math.max(0, y-buffer);
        int endX = Math.min(width, x + w + buffer);
        int endY = Math.min(length, y + l + buffer);

        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                if (!nodeDisponible(i, j)) return false;
            }
        }
        return true;
    }

    /**
     * @brief Modifie l’état d’occupation d’une zone rectangulaire.
     * @param x Coordonnée X de départ.
     * @param y Coordonnée Y de départ.
     * @param w Largeur en cellules.
     * @param l Longueur en cellules.
     * @param occupe true pour marquer la zone occupée, false pour la libérer.
     */
    private void setOccupeZone(int x, int y, int w, int l, boolean occupe, int buffer) {
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < l; dy++) {
                grid[x + dx][y + dy].setOccupe(occupe);
            }
        }

        if (buffer > 0) {
            for (int i = x - buffer; i <= x + w + buffer -1; i++) {
                for (int j = y - buffer; j <= y + l + buffer -1; j++) {
                    if (i >=0 && i < width && j >= 0 && j < length ) {
                        if (i < x || i >= x + w || j < y || j >= y + l) {
                            grid[i][j].setOccupe(occupe);
                        }
                    }
                }
            }
        }
    }

    private void setOcccupeZoneFil(int x, int y, int w, int l, boolean occupe){
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < l; dy++) {
                grid[x + dx][y + dy].setOccupe(occupe);
            }
        }
    }

    /**
     * @brief Place un meuble dans la salle s’il y a suffisamment d’espace.
     * @param meuble L’objet @ref ElementMobile à placer.
     * @return true si le placement a réussi, false sinon.
     */
    public boolean placerMeuble(ElementMobile meuble) {
        //Récuération des différents paramètre du meuble
        int w = meuble.getWidth();
        int l = meuble.getLength();
        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();

        final int buffer = 3;

        if (!zoneLibre(x, y, w, l, buffer)) {
            throw new IllegalArgumentException("Zone occupée ou trop proche d’un autre meuble");

        }
        setOccupeZone(x, y, w, l, true, buffer);
        meubles.add(meuble);
        return true;
    }

    /**
     * @brief Retire un meuble de la salle et libère sa zone.
     * @param meuble L’objet @ref ElementMobile à retirer.
     * @return true si le meuble a été retiré avec succès.
     */
    public boolean enleverMeuble(ElementMobile meuble) {
        if(!meubles.contains(meuble)) return false;

        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();
        int w = meuble.getWidth();
        int l = meuble.getLength();

        final int buffer = 3;

        setOccupeZone(x, y, w, l, false, buffer);
        meubles.remove(meuble);
        return true;
    }

    /**
     * @brief Déplace un meuble vers une nouvelle position.
     * Libère la zone actuelle, vérifie la disponibilité du nouvel emplacement,
     * et met à jour la position si le déplacement est possible.
     * @param meuble L’objet @ref ElementMobile à déplacer.
     * @param x Nouvelle coordonnée X.
     * @param y Nouvelle coordonnée Y.
     * @return true si le déplacement est réussi, false sinon.
     */
    public boolean modifierPositionMeuble(ElementMobile meuble, int x, int y) {
        ElementMobile cible = null;
        for (ElementMobile m : meubles) {
            if (m == meuble) { cible = m; break; }
        }
        if (cible == null) return false;

        int oldX = cible.getPosition().getPositionX();
        int oldY = cible.getPosition().getPositionY();
        int w = cible.getWidth();
        int l = cible.getLength();

        final int buffer = 3;

        setOccupeZone(oldX, oldY, w, l, false, buffer);
        if (!zoneLibre(x, y, w, l, buffer)) {
            setOccupeZone(oldX, oldY, w, l, true, buffer);
            return false;
        }
        cible.setPosition(x, y);
        setOccupeZone(x, y, w, l, true, buffer);
        return true;

    }

    /**
     * @brief Modifie la taille d’un meuble existant si l’espace le permet.
     * @param m L’objet @ref ElementMobile à redimensionner.
     * @param newW Nouvelle largeur (en cellules).
     * @param newL Nouvelle longueur (en cellules).
     * @return true si le redimensionnement est réussi, false sinon.
     */
    public boolean modifierTailleMeuble(ElementMobile m, int newW, int newL) {

        if (!meubles.contains(m)) return false;

        int x = m.getPosition().getPositionX();
        int y = m.getPosition().getPositionY();

        int oldW = m.getWidth();
        int oldL = m.getLength();

        final int buffer = 3;

        setOccupeZone(x, y, oldW, oldL, false, buffer);

        if (!zoneLibre(x, y, newW, newL, buffer)) {
            setOccupeZone(x, y, oldW, oldL, true, buffer);
            return false;
        }

        m.setCustomSize(newW, newL);
        setOccupeZone(x, y, newW, newL, true, buffer);
        return true;
    }

    /**
     * @brief Redimensionne la salle tout en préservant les meubles existants.
     * Vérifie d’abord qu’aucun meuble ne dépasserait les nouvelles limites.
     * Si la redimension est possible, la grille est réinitialisée avec les
     * nouvelles dimensions et les meubles sont réappliqués à leur position.
     * @param newWidth  Nouvelle largeur de la salle (en cellules).
     * @param newLength Nouvelle longueur de la salle (en cellules).
     * @return true si la redimension a été effectuée avec succès, false sinon.
     */
    public synchronized boolean redimensionner(int newWidth, int newLength) {
        final int buffer = 3;
        if (newWidth < 1 || newLength < 1) return false;
        for (ElementMobile m : meubles) {
            int x = m.getPosition().getPositionX();
            int y = m.getPosition().getPositionY();
            int w = m.getWidth();
            int l = m.getLength();
            if (x + w > newWidth || y + l > newLength) {
                return false; // un meuble dépasserait -> on refuse
            }
        }
        this.width  = newWidth;
        this.length = newLength;
        this.grid   = new Nodes[newWidth][newLength];
        initGrid();
        for (ElementMobile m : meubles) {
            int x = m.getPosition().getPositionX();
            int y = m.getPosition().getPositionY();
            int w = m.getWidth();
            int l = m.getLength();
            setOccupeZone(x, y, w, l, true, buffer);
        }
        return true;
    }

}
