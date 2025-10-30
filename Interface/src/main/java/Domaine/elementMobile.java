package Domaine;

import Domaine.Meublier;


public class elementMobile {
    private int x;
    private int y;
    private boolean drain;
    private Meublier meuble;

    public  elementMobile(Meublier meuble) {
        this.meuble = meuble;
        this.drain = meuble.isDrain();
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }

    public void  setX(int x) {
        this.x = x;
    }
    public void setY(int y) {
        this.y = y;
    }

/*    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }*/

    public Meublier getMeuble() {
        return meuble;
    }

    public int getWidth() {
        return meuble.getWidth();
    }
    public int getHeight() {
        return meuble.getHeight();
    }

/*    public boolean isDrain() {
        return meuble.isDrain();
    }

    public void setDrain(boolean drain, int x, int y) {
        this.drain = drain;
        this.x = x;
        this.y = y;

    }

    public boolean isChauffant() {
        return meuble.isChauffant();
    }*/



}
