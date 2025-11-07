/**
 * Aucunement certain que ça marche.
 * en faisant des recherches, je suis tombé sur un bouton fantomme dans la layer drag de JLayeredPanel
 */
package gui;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.util.HashMap;

import Domaine.Meublier;
import Domaine.SalleDeBain;
import Domaine.ElementMobile;

import javax.swing.*;


public class dragController extends MouseMotionAdapter implements MouseListener{
    private final gui_HeatMyFloor gui;
    private final SalleDeBain salle;
    private final GridPanel gridPanel;
    private HashMap<JButton, Meublier> boutonEnum;
    private final JLayeredPane layeredPane;

    JButton boutonActuel = null;
    Meublier meubleActuel = null;



    Point offset;
    int initX = 0;
    int initY = 0;
    int sourisX = 0;
    int sourisY = 0;

    /**
     * @brief Constructeur du dragController(outil de Drag and Drop)
     * @param gui un objet de la classe gui_HeatMyFLoor
     * @param salle un objet de SalleDeBain
     * @param gridPanel un objet de GridPanel
     * @param layeredPane un objet de JLayeredPanel
     */
    public dragController(gui_HeatMyFloor gui, SalleDeBain salle, GridPanel gridPanel,
                          JLayeredPane layeredPane) {
        this.salle = salle;
        this.gridPanel = gridPanel;
        this.gui = gui;
        this.boutonEnum = new HashMap<>();
        this.layeredPane = layeredPane;
        boutonEnum.put(gui.getToiletteButton(), Meublier.TOLETTE);

    }

    /**
     * @brief Lorsque le bouton de la souris est appuyé et reste appuyé, l'action de choisir le bouton est en marche
     * @param e l'événement à mettre en marche
     */
    @Override
    public void mousePressed(MouseEvent e) {

        //Boucle pour choisir les caractérisqtiques du meubles selon le bouton choisi
        for (JButton clicButton : boutonEnum.keySet()) {
            //On prend le la source du components où la souris à cliqué
            if (clicButton == e.getSource()) {
                Point p = SwingUtilities.convertPoint(clicButton.getParent(), clicButton.getLocation(), layeredPane);
                boutonActuel = clicButton;
                meubleActuel = boutonEnum.get(clicButton);
                clicButton.setLocation(p);
                layeredPane.add(clicButton, JLayeredPane.DRAG_LAYER);
                layeredPane.repaint();
                break;
            }

        }
        //Si aucun bouton d'appuyer, on renvoie rien
        if  (boutonActuel == null) {
            return;
        }

        //On sauvegarde les coordonnées
        Point p = SwingUtilities.convertPoint(boutonActuel.getParent(), boutonActuel.getLocation(), layeredPane);
        initX = p.x;
        initY = p.y;
        sourisX = e.getX();
        sourisY = e.getY();
        offset = e.getPoint();

    }

    /**
     * @brief Lorsque la souris est déplacer et qu'on bouton est appuyé. Fais l'action de déplacer le components
     * @param e l'événement à mettre en marche
     */
    @Override
    public void mouseDragged(MouseEvent e) {
        Point p = SwingUtilities.convertPoint(boutonActuel, e.getPoint(), layeredPane);
        boutonActuel.setLocation(p.x - offset.x, p.y - offset.y);
        layeredPane.repaint();
    }

    /**
     * @biref Lorsque le bouton est relâché, le component est laché sur la grille de GridPanel.
     * @param e l'événement à mettre en marche
     */
    @Override
    public void mouseReleased(MouseEvent e) {

        if (boutonActuel == null || meubleActuel == null) {
            return;
        }

        layeredPane.remove(boutonActuel);

        ElementMobile meuble = new ElementMobile(null, meubleActuel);

        int pixelToCoordX = boutonActuel.getX() / gridPanel.getCellsize();
        int pixelToCoordY = boutonActuel.getY() / gridPanel.getCellsize();

        //ChatGPT -- début
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = pixelToCoordX;
        gbc.gridy = pixelToCoordY;

        gridPanel.add(boutonActuel, gbc);

        gridPanel.revalidate();
        gridPanel.repaint();
        //ChatGPT -- fin

        //boolean disponible = salle.placerMeuble(meuble, pixelToCoordX, pixelToCoordY);

/*
        if (!disponible) {
            boutonActuel.setLocation(initX, initY);
        }
*/
        boutonActuel = null;
        meubleActuel = null;
    }


    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
