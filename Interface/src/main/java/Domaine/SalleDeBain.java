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

    private boolean zoneLibre(int x, int y, int w, int l) {
        if (x < 0 || y < 0 || x + w > width || y + l > length) return false;
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < l; dy++) {
                if (!nodeDisponible(x + dx, y + dy)) return false;
            }
        }
        return true;
    }

    private void setOccupeZone(int x, int y, int w, int l, boolean occupe) {
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < l; dy++) {
                grid[x + dx][y + dy].setOccupe(occupe);
            }
        }
    }

    public boolean placerMeuble(ElementMobile meuble) {
        //Récuération des différents paramètre du meuble
        int w = meuble.getWidth();
        int l = meuble.getLength();
        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();

        if (!zoneLibre(x, y, w, l)) {
            return false;
        }
        setOccupeZone(x, y, w, l, true);
        meubles.add(meuble);
        return true;
    }


    public boolean enleverMeuble(ElementMobile meuble) {
        if(!meubles.contains(meuble)) return false;

        int x = meuble.getPosition().getPositionX();
        int y = meuble.getPosition().getPositionY();
        int w = meuble.getWidth();
        int l = meuble.getLength();

        setOccupeZone(x, y, w, l, false);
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
        // libère l’ancienne zone
            int oldW = cibleMeuble.getWidth();
            int oldL = cibleMeuble.getLength();
            int oldX = cibleMeuble.getPosition().getPositionX();
            int oldY = cibleMeuble.getPosition().getPositionY();
            setOccupeZone(oldX, oldY, oldW, oldL, false);

            // tente nouvelle position
            int w = cibleMeuble.getWidth();
            int l = cibleMeuble.getLength();

            if (!zoneLibre(x, y, w, l)) {
                // rétablit ancienne occupation si impossible
                setOccupeZone(oldX, oldY, oldW, oldL, true);
                return false;
            }

            meubles.remove(cibleMeuble);
            cibleMeuble.setPosition(x, y);
            setOccupeZone(x, y, w, l, true);
            meubles.add(cibleMeuble);
            statutAction = true;
        }

        return statutAction;
    }
    public boolean modifierTailleMeuble(ElementMobile m, int newW, int newL) {
        if (!meubles.contains(m)) return false;

        int x = m.getPosition().getPositionX();
        int y = m.getPosition().getPositionY();

        int oldW = m.getWidth();
        int oldL = m.getLength();

        setOccupeZone(x, y, oldW, oldL, false);

        if (!zoneLibre(x, y, newW, newL)) {
            setOccupeZone(x, y, oldW, oldL, true);
            return false;
        }

        m.setCustomSize(newW, newL);
        setOccupeZone(x, y, newW, newL, true);
        return true;
    }
}
