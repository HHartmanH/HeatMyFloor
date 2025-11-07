package Domaine;

import java.util.ArrayList;
import java.util.List;


public class SalleDeBain {
    private int width;
    private int length;
    private Nodes[][] grid;
    private List<ElementMobile> meubles;

    public SalleDeBain(int width, int length) {
        this.width = width;
        this.length = length;
        this.grid = new Nodes[width][length];
        this.meubles = new ArrayList<>();

        for (int x = 0; x < width; x++){
            for (int y = 0; y < length; y++) {
                grid[x][y] = new Nodes(x, y, true);
            }
        }
    }

    public Nodes getNode(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= length) {
            return null;
        }
        return grid[x][y];
    }

    public boolean estZoneInterdite(int x, int y) {
        return false;
    }

    public int getWidth() {
        return width;
    }
    public int getLength() {
        return length;
    }

    public boolean nodeDisponible(int x, int y) {
        Nodes node = getNode(x, y);
        return node != null && !node.isOccupe() && node.isZoneDisponible();
    }

    public List<ElementMobile> getMeubles() {
        return meubles;
    }

    public boolean placerMeuble(ElementMobile meuble) {

        //Récuération des différents paramètre du meuble
        int width = meuble.getMeuble().getWidth();
        int length = meuble.getMeuble().getLength();
        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();


        //Boucle afin de déterminer si l'espace est libre
        for (int dx = 0; dx < width; dx++ ) {
            for (int dy = 0; dy < length; dy++ ) {
                if (!nodeDisponible(x + dx,y + dy)) {
                    return false;
                }
            }
        }

        //Boucle pour modifier l'état occuper pour la zone du meuble
        for (int dx = 0; dx < width; dx++ ) {
            for (int dy = 0; dy < length; dy++ ) {
                    grid[x + dx][y + dy].setOccupe(true);
            }
        }

        //Ajouter le meuble dans la liste des meubles présent dans la carte
        meubles.add(meuble);
        return true;
    }


    public boolean enleverMeuble(ElementMobile meuble) {
        //Si aucun meuble dans la liste de meubles, retourne false
        if(!meubles.contains(meuble)) return false;

        int startX = meuble.getPosition().getPositionX();
        int startY = meuble.getPosition().getPositionY();
        int width = meuble.getMeuble().getWidth();
        int length = meuble.getMeuble().getLength();

        // Boucle sur (x, y) de la position du meuble.
        // Si la node n'est pas disponible au position (dx,dy), modifier l'état occupé à cette position
        for (int dx = 0; dx < width; dx++ ) {
            for (int dy = 0; dy < length; dy++ ) {
                if (!nodeDisponible(dx, dy)) {
                    grid[startX + dx][startY + dy].setOccupe(false);

                }
            }
        }

        meubles.remove(meuble);
        return true;
    }

    /**
     *
     * @param meuble le meuble dont on souhaite modifier la position
     * @param x la nouvelle position du meuble par rapport à l'axe des abscisses
     * @param y la nouvelle position du meuble par rapport à l'axe des ordonnées
     * @return un boolean indiquant si l'aciton a été efectuée avec succès ou non
     */
    public boolean modifierPositionMeuble(ElementMobile meuble, int x, int y) {

        //Récupération des paramètres du meuble
        Point initPosition = meuble.getPosition();
        Meublier nomMeuble = meuble.getMeuble();

        //Initialisation du statut de l'action à False
        boolean statutAction = false;

        //Initialisation de l'objet ElementMobile cible
        ElementMobile cibleMeuble = null;

        //Récupération du meuble dans la liste
        for (ElementMobile m : meubles) {

            //Si le meuble correspond, on stop la loop
            if (m.getPosition().getPositionX() == initPosition.getPositionX() &&
                    m.getPosition().getPositionY() == initPosition.getPositionY() &&
                    m.getMeuble() == nomMeuble) {

                cibleMeuble = m;
                break;
            }

        }

        if (cibleMeuble != null) {

            //Retirer le meuble de la liste
            meubles.remove(cibleMeuble);

            //Changement de la position
            cibleMeuble.setPosition(x, y);

            //Replacer le meuble et déterminer si bien fait
            statutAction = placerMeuble(cibleMeuble);

            statutAction = true;
        }

        //Retourner le statut de l'action
        return statutAction;
    }

}
