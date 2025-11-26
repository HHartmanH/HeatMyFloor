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

        int nodesX = gridPanel.screenToNodeX(X);
        int nodesY = gridPanel.screenToNodeY(Y);

        String xImperial = toImperial(nodesX);
        String yImperial = toImperial(nodesY);

        label.setText("X : " + xImperial + "   Y : " + yImperial);

        //if (nodesX < 0 && nodesY < 0 && nodesX > 0 && nodesY > 0) {}

    }


    private String toImperial(int cells) {
        if (cells < 0) {
            return "X";
        }

        int feet = cells / 24;         // 24 cases = 1'
        int rem  = cells % 24;

        int inches = rem / 2;          // 2 cases = 1"
        boolean half = (rem % 2) == 1; // 1 case restant = 1/2"

        StringBuilder sb = new StringBuilder();
        sb.append(feet).append("'");   // pieds

        sb.append(inches).append("\""); // pouces entiers

        if (half) { //pouces moité
            sb.append("1/2");
        }

        return sb.toString();
    }
}
