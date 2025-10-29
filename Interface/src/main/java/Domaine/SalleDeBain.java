package Domaine;

import org.w3c.dom.Node;

import javax.swing.*;

public class SalleDeBain {
    private int width;
    private int height;
    private Nodes[][] grid;

    public SalleDeBain(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Nodes[width][height];

        for (int x = 0; x < width; x++){
            for (int y = 0; y < height; y++) {
                grid[x][y] = new Nodes(x, y, true);
            }
        }
    }

    public Nodes getNode(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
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
    public int getHeight() {
        return height;
    }

    public boolean nodeDisponible(int x, int y) {
        Nodes node = getNode(x, y);
        return node.isOccupe() && node.isZoneDisponible();
    }

    public boolean placeMeuble(int x, int y) {
        if (!nodeDisponible(x, y)) return false;
        getNode(x, y).setOccupe(true);
        return true;
    }


    public boolean enleverMeuble(int x, int y) {
        Nodes node = getNode(x, y);
        if (node == null) return false;
        node.setOccupe(false);
        return true;
    }


}
