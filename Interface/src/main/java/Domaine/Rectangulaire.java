/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Domaine;

import Domaine.Forme;

/**
 *
 * @author danga
 */
public class Rectangulaire extends Forme{

    private int width;
    private int length;

    public Rectangulaire (int width , int length)
    {
        if (width <= 0 || length <= 0)
        {
            throw new IllegalArgumentException("Dimensions invalides");
        }
        else
        {

            this.width = width;
            this.length = length;
        }
    }

    @Override
    public boolean containsPoint(int x, int y)
    {
        return x > 0 && y > 0 && x < width && y < length;
    }

    @Override
    public boolean rectInside(int x, int y, int l, int p)
    {
        return x >= 0 && y >= 0 && (x + l) <= width && (y + p) <= length;
    }

    @Override
    public int getWidth()
    {
        return width;
    }

    @Override
    public int getLength()
    {
        return length;
    }

    @Override
    public boolean redimensionner(int newWidth, int newLength) {
        if (newWidth <= 0 || newLength <= 0) return false;
        this.width = newWidth;
        this.length = newLength;
        return true;
    }

}
