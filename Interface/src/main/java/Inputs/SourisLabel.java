package Inputs;

import Controleur.Controleur;
import Domaine.Nodes;
import Domaine.SalleDeBain;
import DomaineDTO.NodesDTO;
import gui.GridPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.event.*;

public class SourisLabel implements MouseMotionListener {
    private final JLabel label;
    private final Controleur controleur;
    private final GridPanel gridPanel;
    private final Zoom zoom;

    /**
     * @brief Constructeur de la classe sourisLabel
     * @param label
     * @param controleur
     * @param gridPanel
     * @param zoom
     */
    public SourisLabel(JLabel label, Controleur controleur, GridPanel gridPanel, Zoom zoom) {
        this.label = label;
        this.controleur = controleur;
        this.gridPanel = gridPanel;
        this.zoom = zoom;
    }

    @Override
    public void mouseDragged(MouseEvent e) {
    }

    /**
     * @brief Affiche les coordonées selon l'écran de la souris
     * @param e the event to be processed
     */
    @Override
    public void mouseMoved(MouseEvent e) {
        int X = e.getX();
        int Y = e.getY();

        double zoomAppliquer = gridPanel.getCellsize() * zoom.getZoom();

        int nodesX = (int) (X / zoomAppliquer);
        int nodesY = (int) (Y / zoomAppliquer);


        label.setText("X : " + nodesX + " Y : " + nodesY);


        if (nodesX < 0 && nodesY < 0 && nodesX > 0 && nodesY > 0) {}


    }
}
