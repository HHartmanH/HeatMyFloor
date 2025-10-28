package Domaine;

public class Nodes {
    int x;
    int y;
    boolean zoneDisponible;
    boolean espaceLibre;

    public Nodes(int x, int y) {
        this.x = x;
        this.y = y;
        zoneDisponible = true;
        espaceLibre = true;
    }

    public int  getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int  getY() {
        return x;
    }

    public void setY(int x) {
        this.x = x;
    }

    public void setZoneDisponible(boolean zoneDisponible) {
        this.zoneDisponible = zoneDisponible;
    }

    public boolean isZoneDisponible() {
        return zoneDisponible;
    }

    public void setEspaceLibre(boolean espaceLibre) {
        this.espaceLibre = espaceLibre;
    }

    public boolean isEspaceLibre() {
        return espaceLibre;
    }




}
