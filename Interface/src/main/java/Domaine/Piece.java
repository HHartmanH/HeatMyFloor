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
 * - la modification de la position et de la taille des meubles ;
 * - la modification de la position et de la taille des drain
 * - la redimension de la salle de bain avec préservation du contenu.
 */
package Domaine;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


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
public class Piece {

    private int width;
    private int length;
    private Nodes[][] grid;
    private List<ElementMobile> meubles;
    private List<Drain> drains_presents;
    private Membrane membrane;
    private List<Point> formeIrreguliere = null;


    /**
     * @param width  Largeur de la salle (en cellules).
     * @param length Longueur de la salle (en cellules).
     * @brief Constructeur principal de la salle de bain.
     * Initialise la salle avec une grille vide de dimensions données.
     */
    public Piece(int width, int length) {
        this.width = width;
        this.length = length;
        this.grid = new Nodes[width][length];
        this.meubles = new ArrayList<>();
        this.drains_presents = new ArrayList<>();
        initGrid();
        this.membrane = new Membrane(width, length);
        this.membrane.regenSurface(meubles, drains_presents, grid);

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
     * @param x Position sur l’axe des abscisses.
     * @param y Position sur l’axe des ordonnées.
     * @return L’objet @ref Nodes correspondant ou `null` si hors limite.
     * @brief Retourne la node correspondant aux coordonnées spécifiées.
     */
    public Nodes getNode(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= length) {
            return null;
        }
        return grid[x][y];
    }

    /**
     * @param x Coordonnée X.
     * @param y Coordonnée Y.
     * @return false (fonction prête à être étendue ultérieurement).
     * @brief Vérifie si une zone est interdite à l’utilisation.
     */
    public boolean estZoneInterdite(int x, int y) {
        return false;
    }

    // @brief Retourne la largeur de la salle (en cellules). */
    public int getWidth() {
        return width;
    }

    //@brief Retourne la longueur de la salle (en cellules). */
    public int getLength() {
        return length;
    }

    public List<Point> getFormeIrreguliere(){
        return formeIrreguliere;
    }

    /**
     * @param x Coordonnée X.
     * @param y Coordonnée Y.
     * @return true si la node n’est pas occupée et est disponible.
     * @brief Vérifie si une node donnée est disponible.
     */
    public boolean nodeDisponible(int x, int y) {
        Nodes node = getNode(x, y);
        return node != null && !node.isOccupe() && node.isZoneDisponible();
    }

    /**
     * @return Une liste d’objets @ref ElementMobile.
     * @brief Retourne la liste des meubles présents dans la salle.
     */
    public List<ElementMobile> getMeubles() {
        return meubles;
    }

    /**
     * @return Une liste d'objet contenant des objets Drain
     * @brief Permet de récupérer la liste des drains présents dans la salle
     */
    public List<Drain> getDrains() {
        return drains_presents;
    }

    /**
     * @param x Coordonnée X de départ.
     * @param y Coordonnée Y de départ.
     * @param w Largeur de la zone.
     * @param l Longueur de la zone.
     * @return true si toutes les nodes sont disponibles.
     * @brief Vérifie si une zone rectangulaire est libre d’occupation.
     */
    public boolean zoneLibre(int x, int y, int w, int l, int buffer, boolean estChauffant) {

        for (int i = x; i < x + w; i++) {
            for (int j = y; j < y + l; j++) {
                if (i < 0 || i >= width || j < 0 || j >= length) return false;
                if (!nodeDisponible(i, j)) return false;
            }
        }

        if (!estChauffant && buffer == 3) {
            return true;
        }
        if (buffer > 0) {
            int startX = Math.max(0, x - buffer);
            int startY = Math.max(0, y - buffer);
            int endX = Math.min(width, x + w + buffer);
            int endY = Math.min(length, y + l + buffer);

            for (int i = startX; i < endX; i++) {
                for (int j = startY; j < endY; j++) {
                    if (i >= x && i < x + w && j >= y && j < y + l) continue;

                    Nodes node = grid[i][j];
                    if (node == null) continue;


                    if (formeIrreguliere != null && !node.isZoneDisponible()) {
                        continue;
                    }

                    if (node.isZoneDisponible() && node.isOccupe()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * @param x      Coordonnée X de départ.
     * @param y      Coordonnée Y de départ.
     * @param w      Largeur en cellules.
     * @param l      Longueur en cellules.
     * @param occupe true pour marquer la zone occupée, false pour la libérer.
     * @brief Modifie l’état d’occupation d’une zone rectangulaire.
     */
    public void setOccupeZone(int x, int y, int w, int l, boolean occupe, int buffer) {

        if (buffer != 0) {
            for (int dx = 0; dx < w; dx++) {
                for (int dy = 0; dy < l; dy++) {
                    grid[x + dx][y + dy].setOccupe(occupe);
                }
            }

            if (buffer > 0) {
                for (int i = x - buffer; i <= x + w + buffer - 1; i++) {
                    for (int j = y - buffer; j <= y + l + buffer - 1; j++) {
                        if (i >= 0 && i < width && j >= 0 && j < length) {
                            if (i < x || i >= x + w || j < y || j >= y + l) {
                                grid[i][j].setOccupe(occupe);
                            }
                        }
                    }
                }
            }
        }

        regenMembraneSurface();
    }

    public void setOcccupeZoneFil(int x, int y, int w, int l, boolean occupe) {
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < l; dy++) {
                grid[x + dx][y + dy].setOccupe(occupe);
            }
        }
    }

    // Pour nettoyer l'ancienne zone occupee lorsquon deplace le meuble
    public void clearOccupeZone(int x, int y, int w, int l, int buffer) {
        setOccupeZone(x, y, w, l, false, buffer);
    }

    /**
     * @param meuble L’objet @ref ElementMobile à placer.
     * @return true si le placement a réussi, false sinon.
     * @brief Permet de placer un meuble ou un élément chauffant dans la salle s’il y a suffisamment d’espace.
     */

    public boolean placerMeuble(ElementMobile meuble) {
        int w = meuble.getWidth();
        int l = meuble.getLength();
        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();

        boolean chauffant  = meuble.isChauffant();
        boolean thermostat = meuble.isThermostat();

        int buffer;
        if (thermostat) {
            buffer = 0;
        } else if (chauffant) {
            buffer = 8;
            // Colle au mur en tenant compte de la forme de la pièce
            Point snapped = snapChauffantToMur(meuble);
            if (snapped == null) return false;
            x = snapped.getPositionX();
            y = snapped.getPositionY();
            meuble.setPosition(x, y);

        } else {
            buffer = 3;
        }

        if (!zoneLibre(x, y, w, l, buffer, chauffant)) {
            throw new IllegalArgumentException("Emplacement déjà occupé / marge insuffisante");
        }

        setOccupeZone(x, y, w, l, true, buffer);
        meubles.add(meuble);

        regenMembraneNow();
        return true;
    }


    /**
     * @param meuble L’objet @ref ElementMobile à retirer.
     * @return true si le meuble a été retiré avec succès.
     * @brief Retire un meuble de la salle et libère sa zone.
     */
    public boolean enleverMeuble(ElementMobile meuble) {
        if (!meubles.contains(meuble)) return false;

        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();
        int w = meuble.getWidth();
        int l = meuble.getLength();
        boolean chauffant = meuble.isChauffant();

        int buffer;

        if (chauffant) {
            buffer = 8;
        } else {
            buffer = 3;
        }

        setOccupeZone(x, y, w, l, false, buffer);
        meubles.remove(meuble);

        regenMembraneNow();

        return true;
    }

    /**
     * @param meuble L’objet @ref ElementMobile à déplacer.
     * @param x      Nouvelle coordonnée X.
     * @param y      Nouvelle coordonnée Y.
     * @return true si le déplacement est réussi, false sinon.
     * @brief Déplace un meuble vers une nouvelle position, avec spon drain si applicable
     * Libère la zone actuelle, vérifie la disponibilité du nouvel emplacement,
     * et met à jour la position si le déplacement est possible.
     */
    public boolean modifierPositionMeuble(ElementMobile meuble, int x, int y) {
        ElementMobile cible = null;
        for (ElementMobile m : meubles) {
            if (m == meuble) {
                cible = m;
                break;
            }
        }
        if (cible == null) return false;

        int oldX = cible.getPosition().getPositionX();
        int oldY = cible.getPosition().getPositionY();
        int w = cible.getWidth();
        int l = cible.getLength();

        int buffer;
        boolean chauffant = meuble.isChauffant();
        boolean thermostat = meuble.isThermostat();

        if (chauffant) {
            buffer = 8;
        } else if (thermostat){
            buffer = 0;
        } else {
            buffer = 3;
        }

        Drain d = cible.getDrain();

        int oldDx = 0, oldDy = 0, dSize = 0, bufferDrain = 0;
        if (d != null) {
            oldDx = d.getPositionX();
            oldDy = d.getPositionY();
            dSize = d.getDiametre();
            bufferDrain = d.getBuffer();
        }

        //  on efface anciennes empreintes
        if (d != null) clearOccupeZone(oldDx, oldDy, dSize, dSize, bufferDrain);
        clearOccupeZone(oldX, oldY, w, l, buffer);

        //calcul translation du drain : CHAT GPT
        int dx = x - oldX;
        int dy = y - oldY;
        int newDx = (d != null) ? oldDx + dx : 0;
        int newDy = (d != null) ? oldDy + dy : 0;

        // On garde lancienne zone si la zone cible du meuble est occupée
        if (!zoneLibre(x, y, w, l, buffer, chauffant)) {
            setOccupeZone(oldX, oldY, w, l, true, buffer);
            if (d != null) setOccupeZone(oldDx, oldDy, dSize, dSize, true, bufferDrain);
            return false;
        }

        // On garde lancienne zone si la zone cible du drain est occupée
        if (d != null && !zoneLibre(newDx, newDy, dSize, dSize, bufferDrain, chauffant)) {
            setOccupeZone(oldX, oldY, w, l, true, buffer);
            setOccupeZone(oldDx, oldDy, dSize, dSize, true, bufferDrain);
            regenMembraneNow();

            return false;
        }

        cible.setPosition(x, y);
        if (d != null) {
            d.setPosition(newDx, newDy);
            setOccupeZone(newDx, newDy, dSize, dSize, true, bufferDrain);

            d.setInMur(false);
        }

        setOccupeZone(x, y, w, l, true, buffer);
        regenMembraneNow();
        return true;

    }


    /**
     * @param m    L’objet @ref ElementMobile à redimensionner.
     * @param newW Nouvelle largeur (en cellules).
     * @param newL Nouvelle longueur (en cellules).
     * @return true si le redimensionnement est réussi, false sinon.
     * @brief Modifie la taille d’un meuble existant si l’espace le permet.
     */
    public boolean modifierTailleMeuble(ElementMobile m, int newW, int newL) {

        if (!meubles.contains(m)) return false;

        int x = m.getPosition().getPositionX();
        int y = m.getPosition().getPositionY();

        int oldW = m.getWidth();
        int oldL = m.getLength();

        String id = m.getId();

        Drain cibleDrain = null;
        for (Drain d : drains_presents) {
            if (d.getId().equals(id)) {
                cibleDrain = d;
                int diam = d.getDiametre();
                int bufferDrain = d.getBuffer();
                setOccupeZone(x, y, diam, diam, false, bufferDrain);
                break;
            }
        }

        final int buffer = 3;

        setOccupeZone(x, y, oldW, oldL, false, buffer);

        if (!zoneLibre(x, y, newW, newL, buffer, false)) {
            setOccupeZone(x, y, oldW, oldL, true, buffer);
            return false;
        }

        m.setCustomSize(newW, newL);
        setOccupeZone(x, y, newW, newL, true, buffer);

        if (cibleDrain != null) {
            int diamDrain = cibleDrain.getDiametre();
            int bufferDrain = cibleDrain.getBuffer();
            setOccupeZone(x, y, diamDrain, diamDrain, true, bufferDrain);
        }

        regenMembraneNow();

        return true;
    }

    /**
     * @param newWidth  Nouvelle largeur de la salle (en cellules).
     * @param newLength Nouvelle longueur de la salle (en cellules).
     * @return true si la redimension a été effectuée avec succès, false sinon.
     * @brief Redimensionne la salle tout en préservant les meubles existants.
     * Vérifie d’abord qu’aucun meuble ne dépasserait les nouvelles limites.
     * Si la redimension est possible, la grille est réinitialisée avec les
     * nouvelles dimensions et les meubles sont réappliqués à leur position.
     */
    public synchronized boolean redimensionnerSalle(int newWidth, int newLength) {
        final int buffer = 3;
        if (newWidth < 1 || newLength < 1) return false;
        for (ElementMobile m : meubles) {
            int x = m.getPosition().getPositionX();
            int y = m.getPosition().getPositionY();
            int w = m.getWidth();
            int l = m.getLength();
            if (x + w > newWidth || y + l > newLength) {
                return false;
            }
        }
        this.width = newWidth;
        this.length = newLength;
        this.grid = new Nodes[newWidth][newLength];
        initGrid();
        for (ElementMobile m : meubles) {
            int x = m.getPosition().getPositionX();
            int y = m.getPosition().getPositionY();
            int w = m.getWidth();
            int l = m.getLength();
            setOccupeZone(x, y, w, l, true, buffer);
        }
        if (membrane != null) {
            // recréer une membrane à la nouvelle taille
            this.membrane = new Membrane(newWidth, newLength);
            this.membrane.regenSurface(meubles, drains_presents,grid);
        }
        return true;
    }

    /**
     * @param drain  un objet Drain à placer
     * @param meuble un objet ElementMobile à placer.
     * @return Un booléen indiquant si le drain et le meuble ont été placés avec succès
     * @brief Permet de placer des meubles avec un drain
     */
    public boolean placerMeubleDrain(Drain drain, ElementMobile meuble) {
        int position_y = drain.getPositionY();
        int position_x = drain.getPositionX();
        int longeurDrain = drain.getDiametre();
        int largeurDrain = drain.getDiametre();
        int largeurMeuble = meuble.getWidth();
        int longeurMeuble = meuble.getLength();
        String id = meuble.getId();

        drain.setID(id);

        if (meuble.getMeublier() == Meublier.TOILETTE) {
            drain.setBuffer(10);
        }

        int bufferDrain = drain.getBuffer();
        int bufferMeuble = 3;

        if (!zoneLibre(position_x, position_y, largeurDrain, longeurDrain, bufferDrain, false)) {
            return false;
        }

        boolean inWidth = position_x + largeurDrain <= position_x + largeurMeuble;
        boolean inLength = position_y + longeurDrain <= position_y + longeurMeuble;

        if (!inWidth || !inLength) {
            return false;
        }

        setOccupeZone(position_x, position_y, largeurDrain, longeurDrain, true, bufferDrain);
        setOccupeZone(position_x, position_y, largeurMeuble, longeurMeuble, true, bufferMeuble);

        drains_presents.add(drain);
        meubles.add(meuble);
        regenMembraneNow();

        return true;
    }

    /**
     * @param meuble L’objet lementMobile à retirer.
     * @param drain  L'objet Drain à retirer
     * @return un boolean indiquant si le meuble et son drain ont été retirés avec succès.
     * @brief Retire un meuble et son drain de la salle et libère sa zone.
     */
    public boolean enleverMeubleDrain(ElementMobile meuble, Drain drain) {
        if (!meubles.contains(meuble) && !drains_presents.contains(drain)) return false;

        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();
        int w = meuble.getWidth();
        int l = meuble.getLength();

        int xDrain = drain.getPositionX();
        int yDrain = drain.getPositionY();
        int diametre = drain.getDiametre();

        int bufferMeuble = 3;
        int bufferDrain = drain.getBuffer();

        setOccupeZone(x, y, w, l, false, bufferMeuble);
        setOccupeZone(xDrain, yDrain, diametre, diametre, false, bufferDrain);

        meubles.remove(meuble);
        drains_presents.remove(drain);
        regenMembraneNow();

        return true;
    }


    /**
     * @param drain        un objet Drain représentant le drain à déplacer
     * @param newPositionX un entier indiquant la nouvelle position du drain selon l'axe des abcisses
     * @param newPositionY un entier indiquant la nouvelle position du drain selon l'axe des ordonnées
     * @return un booléen indiquant si la modification a été effectuée avec succès ou non
     * @brief Permet de modifier la position d'un drain
     */
    public boolean modifierPositionDrain(Drain drain, int newPositionX, int newPositionY) {

        Drain cible = null;
        ElementMobile meuble = null;
        for (ElementMobile m : getMeubles()) {
            Drain md = m.getDrain();
            if (md == null) continue;
            if (md == drain || md.getId().equals(drain.getId())) {
                meuble = m;
                break;
            }
        }
        if (meuble == null) {
            return false;
        }


        int PositionMeubleX = meuble.getPosition().getPositionX();
        int PositionMeubleY = meuble.getPosition().getPositionY();

        int newPositionDrain_x = PositionMeubleX + newPositionX;
        int newPositionDrain_y = PositionMeubleY + newPositionY;


        int bufferDrain = drain.getBuffer();
        int diametre = drain.getDiametre();

        //Trouver le drain dans la liste
        for (Drain dr : drains_presents) {
            if (dr == drain) {
                cible = dr;
                break;
            }
        }

        //Vérification si le drain est dans le meuble
        if (newPositionX > meuble.getWidth() - diametre || newPositionY > meuble.getLength() - diametre) {
            System.out.println(meuble.getWidth());
            System.out.println("erreur ici");
            return false;

        }
        drains_presents.remove(cible);

        int bufferMeuble = 3;

        int oldPositionX = drain.getPositionX();
        int oldPositionY = drain.getPositionY();

        setOccupeZone(oldPositionX, oldPositionY, diametre, diametre, false, bufferDrain);
        setOccupeZone(newPositionDrain_x, newPositionDrain_y, diametre, diametre, true, bufferDrain);

        //Quand on déplace un drain, on s'assure qu'il n'est plus dans le mur
        cible.setInMur(false);

        cible.setPosition(newPositionDrain_x, newPositionDrain_y);
        setOccupeZone(PositionMeubleX, PositionMeubleY, meuble.getWidth(), meuble.getLength(), true, bufferMeuble);

        drains_presents.add(cible);

        regenMembraneNow();
        return true;
    }

    /**
     * @param drainSelectionne le drain à mettre dans le mur
     * @return un boolean indiquant si l'opération a été effectuée avec succès
     * @brief Permet de placer le drain dans le mur
     */
    public boolean drainMur(Drain drainSelectionne, ElementMobile meuble, String direction) {

        Drain cibleDrain = null;

        //Trouver le drain dans la liste
        for (Drain dr : drains_presents) {
            if (dr == drainSelectionne) {
                cibleDrain = dr;
                break;
            } else {
                return false;
            }
        }

        //On définit le mur dans lequel le drain pourra se mettre
        drainSelectionne.setDirectionMur(direction);

        int positionX_meuble = meuble.getPosition().getPositionX();
        int positionY_meuble = meuble.getPosition().getPositionY();
        int longeur_meuble = meuble.getLength();
        int largeur_meuble = meuble.getWidth();

        int positionX_drain = drainSelectionne.getPositionX();
        int positionY_drain = drainSelectionne.getPositionY();
        int diametre = drainSelectionne.getDiametre();
        int bufferDrain = drainSelectionne.getBuffer();

        int longeurPiece = getLength();
        int largeurPiece = getWidth();


        /*
        //vérification si le meuble est collé au mur ou non
        if (positionX_meuble != 0 && positionY_meuble != 0 && positionX_meuble + largeur_meuble != largeurPiece && positionY_meuble + longeur_meuble != longeurPiece) {
            System.out.println("Le meuble doit être collé sur un mur");
            return false;
        }
         */

        //Enlever l'ancienne zone occupée du drain
        setOccupeZone(positionX_drain, positionY_drain, diametre, diametre, false, bufferDrain);
        drains_presents.remove(cibleDrain);

        if ("Gauche".equals(direction)) {

            if (positionX_meuble == 0){
                drainSelectionne.setPosition(0, positionY_drain);
            }
            else{
                drainSelectionne.setPosition(positionX_meuble - (diametre/8), positionY_drain);
            }
            drainSelectionne.setInMur(true);
        } else if ("Bas".equals(direction)) {

            if (positionY_meuble == 0){
                drainSelectionne.setPosition(positionX_drain, 0);
            }
            else{
                drainSelectionne.setPosition(positionX_drain, positionY_drain - (diametre/8));
            }
            drainSelectionne.setInMur(true);
        } else if ("Droite".equals(direction)) {

            drainSelectionne.setPosition(positionX_meuble + largeur_meuble - diametre, positionY_drain);
            drainSelectionne.setInMur(true);
        } else {

            drainSelectionne.setPosition(positionX_drain, positionY_meuble + longeur_meuble - diametre);
            drainSelectionne.setInMur(true);
        }

        setOccupeZone(positionX_meuble, positionY_meuble, largeur_meuble, longeur_meuble, true, 3);
        regenMembraneNow();

        drains_presents.add(drainSelectionne);

        return true;
    }


    /**
     * @param drainInitial un objet Drain déjà placé dont on veut modifier la taille
     * @param NewDiam      un entier représentant la nouvelle taille du drain à placer
     * @return un boolean indiquant si le drain a bien été modifié
     * @brief Permet de modifier le diamètre d'un drain déjà placé
     */
    public boolean ModifierTailleDrain(Drain drainInitial, int NewDiam) {

        Drain cible = null;
        int oldDiam = drainInitial.getDiametre();
        int positionX = drainInitial.getPositionX();
        int positionY = drainInitial.getPositionY();
        int bufferDrain = drainInitial.getBuffer();
        String idDrain = drainInitial.getId();

        for (Drain dr : drains_presents) {
            if (dr == drainInitial) {
                cible = dr;
                break;
            }
        }

        if (cible == null) {
            return false;
        }

        ElementMobile meubleAssocie = null;
        for (ElementMobile m : meubles) {
            if (m.getId().equals(idDrain)) {
                meubleAssocie = m;
                break;
            }
        }

        if (meubleAssocie == null) {
            return false;
        }

        int widthMeuble = meubleAssocie.getWidth();
        int lengthMeuble = meubleAssocie.getLength();
        int positionXMeuble = meubleAssocie.getPosition().getPositionX();
        int positionYMeuble = meubleAssocie.getPosition().getPositionY();

        //     clamp (coin) avec le NOUVEAU diamètre
        int newX = clamp(positionX, positionXMeuble, positionXMeuble + widthMeuble - NewDiam);
        int newY = clamp(positionY, positionYMeuble, positionXMeuble + lengthMeuble - NewDiam);

        clearOccupeZone(positionX, positionY, oldDiam, oldDiam, bufferDrain);

        boolean inWidth = newX >= positionXMeuble && newX + NewDiam <= positionXMeuble + widthMeuble;
        boolean inLength = newY >= positionYMeuble && newY + NewDiam <= positionYMeuble + lengthMeuble;

        if (!inWidth || !inLength) {
            return false;
        }
        drains_presents.remove(drainInitial);
        setOccupeZone(positionX, positionY, oldDiam, oldDiam, false, bufferDrain);

        cible.setDiametre(NewDiam);
        cible.setPosition(newX, newY);
        drains_presents.add(cible);
        setOccupeZone(newX, newY, NewDiam, NewDiam, true, bufferDrain);
        setOccupeZone(meubleAssocie.getPosition().getPositionX(), meubleAssocie.getPosition().getPositionY(), meubleAssocie.getWidth(), meubleAssocie.getLength(), true, 3);

        regenMembraneNow();

        return true;
    }

    // remet v entre lo et hi (bornes inclusives) Methode faite par CHAT pour garder le drain dans les bornes du meuble
    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(v, hi));
    }

    public boolean appliquerFormeIrreguliere(List<Point> sommets) {
        if (sommets == null || sommets.size() < 3) {
            return false;
        }

        if (!PolygonValidator.estValide(sommets)) {
            return false;
        }

        this.formeIrreguliere = new ArrayList<>(sommets);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < length; y++) {
                Point cellule = new Point(x, y);
                boolean estDedans = PolygonValidator.pointDansPolygone(cellule, sommets);
                grid[x][y].setZoneDisponible(estDedans);
                grid[x][y].setOccupe(false);
            }
        }
/*
        final int BUFFER =3;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < length; y++) {
                if (grid[x][y].isZoneDisponible()) {
                    boolean procheDuBord = false;
                    for (int dx = -BUFFER; dx <= BUFFER && !procheDuBord; dx++) {
                        for (int dy = -BUFFER; dy <= BUFFER && !procheDuBord; dy++) {
                            int nx = x + dx;
                            int ny = y + dy;
                            if (nx < 0 || ny < 0 || nx >= width || ny >= length || !grid[nx][ny].isZoneDisponible()) {
                                procheDuBord = true;
                            }
                        }
                    }
                    if (procheDuBord){
                        grid [x][y].setOccupe(true);
                    }
                }
            }
        }
*/
        regenMembraneNow();

        return true;
    }

    // utilitiares   membrane
    public Membrane getMembrane() {
        return membrane;
    }

    public void setMembraneConfig(Membrane.Config cfg) {
        membrane.setConfig(cfg);
        regenMembraneNow();
    }

    public void regenMembraneSurface() {
        membrane.regenSurface(meubles, drains_presents, grid);
    }

    private void regenMembraneNow() {
        if (membrane != null) membrane.regenSurface(meubles, drains_presents, grid);
    }

    public Set<Nodes> nodesOccupees() {
        Set<Nodes> listOccupe = new HashSet<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < length; y++) {

                Nodes nodes = getNode(x, y);

                if (nodes.isOccupe()) {
                    listOccupe.add(nodes);
                }
            }
        }
        return listOccupe;
    }

    public Set<Nodes> nodesDisponibles() {
        Set<Nodes> listDispo = new HashSet<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < length; y++) {

                Nodes nodes = getNode(x, y);

                if (nodes.isZoneDisponible()) {
                    listDispo.add(nodes);
                }
            }
        }
        return listDispo;
    }

    public List<Nodes> voisin(Nodes node){
        int x = node.getX();
        int y = node.getY();

        List<Nodes> listVoisin = new ArrayList<>();

        int[][] directionVoisin = {
                {1,0}, {-1,0}, {0,1}, {0,-1}
        };

        for (int[] direction : directionVoisin) {
            Nodes n = getNode(x+direction[0], y+direction[1]);
            if (n != null) {
                listVoisin.add(n);
            }
        }
        return listVoisin;
    }

    private Fil fil;

    public void setCheminFil(List<Point> p) {
        if (this.fil == null) this.fil = new Fil();
        this.fil.setChemin(p);
    }

    public List<Point> getCheminFil() {
        return (this.fil == null) ? null : this.fil.getChemin();
    }

    public void setEspacementFil(int espacement) {
        if (this.fil == null) this.fil = new Fil();
        this.fil.setEspacement(espacement);
    }

    public int getEspacementFil() {
        return (this.fil == null) ? 6 : this.fil.getEspacement();
    }

    public Fil getFil() { return this.fil; }

    public Point trouverThermostat() {
        for (ElementMobile m : meubles) if (m.isThermostat()) return m.getPosition();
        return null;
    }

    public boolean estPositionFilValide(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= length) return false;
        Nodes node = getNode(x, y);

        if (!node.isZoneDisponible()) return false;

        // Vérifier la zone tampon des murs (3 cellules du bord)
        final int BUFFER_MUR = 3;

        if (formeIrreguliere == null) {
            if (x < BUFFER_MUR || x >= width - BUFFER_MUR ||
                    y < BUFFER_MUR || y >= length - BUFFER_MUR) {
                return false;
            }
        } else {
            // Pièce irrégulière : vérifier si proche d'une cellule non disponible
            for (int dx = -BUFFER_MUR; dx <= BUFFER_MUR; dx++) {
                for (int dy = -BUFFER_MUR; dy <= BUFFER_MUR; dy++) {
                    int nx = x + dx;
                    int ny = y + dy;
                    if (nx < 0 || ny < 0 || nx >= width || ny >= length) {
                        return false;
                    }
                    if (!grid[nx][ny].isZoneDisponible()) {
                        return false;
                    }
                }
            }
        }

        if (node.isOccupe()) return false;

        for (Drain d : drains_presents) {
            int buffer = d.getBuffer();
            int dx = d.getPositionX();
            int dy = d.getPositionY();
            int diam = d.getDiametre();

            if (x >= dx - buffer && x < dx + diam + buffer &&
                    y >= dy - buffer && y < dy + diam + buffer) {
                return false;
            }
        }

        for (ElementMobile m : meubles) {
            if (m.isThermostat()) continue;

            int mx = m.getPosition().getPositionX();
            int my = m.getPosition().getPositionY();
            int mw = m.getWidth();
            int ml = m.getLength();
            int buffer = m.isChauffant() ? 8 : 3;

            if (x >= mx - buffer && x < mx + mw + buffer &&
                    y >= my - buffer && y < my + ml + buffer) {
                return false;
            }
        }

        return true;
    }


    public boolean estPositionDepartValide(Point p) {
        Point thermostat = trouverThermostat();
        if (thermostat != null &&
        p.getPositionX() == thermostat.getPositionX() &&
        p.getPositionY() == thermostat.getPositionY()) {
            return true;
        }

        return estPositionFilValide(
                p.getPositionX(), p.getPositionY()
        );
    }

    public boolean scalePiece(double scaleX, double scaleY) {
        if (scaleX <= 0 || scaleY <= 0) return false;

        int newWidth = (int) Math.round(width * scaleX);
        int newLength = (int) Math.round(length * scaleY);

        if (newWidth < 1 || newLength < 1) return false;

        // Vérifier que tous les meubles scalés rentrent
        for (ElementMobile m : meubles) {
            int newX = (int) Math.round(m.getPosition().getPositionX() * scaleX);
            int newY = (int) Math.round(m.getPosition().getPositionY() * scaleY);
            int w = m.getWidth();
            int l = m.getLength();

            if (newX + w > newWidth || newY + l > newLength) {
                return false;
            }
        }

        // Scaler la forme irrégulière si elle existe
        if (formeIrreguliere != null) {
            List<Point> newForme = new ArrayList<>();
            for (Point p : formeIrreguliere) {
                int newX = (int) Math.round(p.getPositionX() * scaleX);
                int newY = (int) Math.round(p.getPositionY() * scaleY);
                newForme.add(new Point(newX, newY));
            }
            this.formeIrreguliere = newForme;
        }

        // Mettre à jour les dimensions
        this.width = newWidth;
        this.length = newLength;
        this.grid = new Nodes[newWidth][newLength];
        initGrid();

        // Réappliquer la forme irrégulière
        if (formeIrreguliere != null) {
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < length; y++) {
                    Point cellule = new Point(x, y);
                    boolean estDedans = PolygonValidator.pointDansPolygone(cellule, formeIrreguliere);
                    grid[x][y].setZoneDisponible(estDedans);
                }
            }
        }

        // Scaler les POSITIONS des meubles (pas la taille)
        for (ElementMobile m : meubles) {
            int newX = (int) Math.round(m.getPosition().getPositionX() * scaleX);
            int newY = (int) Math.round(m.getPosition().getPositionY() * scaleY);

            m.setPosition(newX, newY);

            int buffer = m.isChauffant() ? 8 : (m.isThermostat() ? 0 : 3);
            setOccupeZone(newX, newY, m.getWidth(), m.getLength(), true, buffer);
        }

        // Scaler les POSITIONS des drains (pas le diamètre)
        for (Drain d : drains_presents) {
            int newX = (int) Math.round(d.getPositionX() * scaleX);
            int newY = (int) Math.round(d.getPositionY() * scaleY);

            d.setPosition(newX, newY);
            setOccupeZone(newX, newY, d.getDiametre(), d.getDiametre(), true, d.getBuffer());
        }

        // Recréer la membrane
        if (membrane != null) {
            this.membrane = new Membrane(newWidth, newLength);
            this.membrane.regenSurface(meubles, drains_presents, grid);
        }

        return true;
    }

    private boolean inPiece(int x, int y) {
        Nodes n = getNode(x, y);
        return n != null && n.isZoneDisponible();
    }

    private boolean rectInsidePiece(int x, int y, int w, int l) {
        for (int i = x; i < x + w; i++) {
            for (int j = y; j < y + l; j++) {
                if (!inPiece(i, j)) return false;
            }
        }
        return true;
    }

    private boolean touchesWallWestRect(int x, int y, int w, int l) {
        for (int j = y; j < y + l; j++) {
            if (inPiece(x, j) && !inPiece(x - 1, j)) return true;
        }
        return false;
    }


    private boolean touchesWallEastRect(int x, int y, int w, int l) {
        int xr = x + w - 1;
        for (int j = y; j < y + l; j++) {
            if (inPiece(xr, j) && !inPiece(xr + 1, j)) return true;
        }
        return false;
    }


    // coller chauufant au mur
    private Point snapChauffantToMur(ElementMobile e) {
        int y = e.getPosition().getPositionY();
        int wantX = e.getPosition().getPositionX();
        int w = e.getWidth(), l = e.getLength();

        // mur OUEST
        Integer westX = null;
        for (int xc = 0; xc <= getWidth() - w; xc++) {
            if (rectInsidePiece(xc, y, w, l) && touchesWallWestRect(xc, y, w, l)) { westX = xc; break; }
        }

        // mur EST
        Integer eastX = null;
        for (int xc = getWidth() - w; xc >= 0; xc--) {
            if (rectInsidePiece(xc, y, w, l) && touchesWallEastRect(xc, y, w, l)) { eastX = xc; break; }
        }

        if (westX == null && eastX == null) return null;
        if (westX != null && eastX != null) {
            int mid = getWidth() / 2;
            return (wantX <= mid) ? new Point(westX, y) : new Point(eastX, y);
        }
        return (westX != null) ? new Point(westX, y) : new Point(eastX, y);
    }


}
