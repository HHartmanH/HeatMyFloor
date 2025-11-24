package Inputs;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Zoom extends MouseAdapter implements MouseWheelListener {
    private double zoom = 0.1;
    private double translateX = 0;
    private double translateY = 0;
    private Point dragDebut;
    private boolean panEnabled = true;

    private final JComponent component;

    public Zoom(JComponent component) {
        this.component = component;
        component.addMouseWheelListener(this);
        component.addMouseListener(this);
        component.addMouseMotionListener(this);
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {

        double oldZoom = zoom;
        if  (e.getWheelRotation() < 0) {
            zoom *= 1.1;
        } else {
            zoom /= 1.1;
        }

        if (zoom < 1e-9) zoom = 1e-9;

        double mouseX = e.getX();
        double mouseY = e.getY();

        translateX = mouseX - (mouseX - translateX) * (zoom / oldZoom);
        translateY = mouseY - (mouseY - translateY) * (zoom / oldZoom);

        component.repaint();

    }

    @Override
    public void mousePressed (MouseEvent e){
        if (panEnabled) {
            dragDebut = e.getPoint();
        }

    }

    @Override
    public void mouseDragged(MouseEvent e){
        if (!panEnabled || dragDebut == null) return;

        int x = e.getX() -dragDebut.x;
        int y = e.getY() -dragDebut.y;

        translateX += x;
        translateY += y;

        dragDebut = e.getPoint();
        component.repaint();
    }
    public  void setPanEnabled(boolean panEnabled) {this.panEnabled = panEnabled;}

    public boolean isPanEnabled() {
        return panEnabled;
    }
    public double getZoom() {return zoom;}
    public double getTranslateX() {return translateX;}
    public double getTranslateY() {return translateY;}



}

