package Domaine;

import javax.swing.*;

public class SalleDeBain {
    private int width;
    private int height;
    private Nodes[][] grid;

    public SalleDeBain(int width, int height) {
        this.width = width;
        this.height = height;
        grid = new Nodes[width][height];

        for (int x = 0 ; x <= width; x++){
            for (int y = 0; y <= height; y++) {
                grid[x][y] = new Nodes(x,y);
            }
        }
    }

    public Nodes getNode(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return grid[x][y];
        }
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

}
