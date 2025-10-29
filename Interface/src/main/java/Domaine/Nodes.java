package Domaine;

import java.util.ArrayList;
import java.util.List;

public class Nodes {
    int x;
    int y;
    boolean zoneDisponible;
    boolean occupe;
    List<Nodes> voisin;

    public Nodes(int x, int y,  boolean zoneDisponible) {
        this.x = x;
        this.y = y;
        this.zoneDisponible = zoneDisponible;
        occupe = false;
        this.voisin = new ArrayList<>();
    }

    public int  getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int  getY() {
        return y;
    }

    public void setY(int x) {
        this.y = y;
    }

    public void setZoneDisponible(boolean zoneDisponible) {
        this.zoneDisponible = zoneDisponible;
    }

    public boolean isZoneDisponible() {
        return zoneDisponible;
    }

    public void setOccupe(boolean espaceLibre) {
        this.occupe = espaceLibre;
    }

    public boolean isOccupe() {
        return occupe;
    }

    public List<Nodes> getVoisin() {
        return voisin;
    }

    public void addVoisin(Nodes voisin) {
        this.voisin.add(voisin);
    }

}
