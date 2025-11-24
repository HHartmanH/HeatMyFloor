import Controleur.Controleur;
import DomaineDTO.SalleDeBainDTO;
import Inputs.Zoom;
import gui.GridPanel;

import static gui.gui_panneauEdition.createMenuBar;

import Domaine.Point;
import gui.gui_panneauEdition;
import javax.swing.JFrame;
import javax.swing.*;
import java.awt.*;
import com.formdev.flatlaf.FlatDarkLaf;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            FlatDarkLaf.setup();
            Controleur controleur = new Controleur();
            SalleDeBainDTO salle = controleur.getSalleDeBain();
            GridPanel gridPanel = new GridPanel(controleur);
            controleur.createSalleDeBain(50,50);

            //Fenêtre principale
            JFrame frame = new JFrame("Heat My Floor");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.add(gridPanel, BorderLayout.CENTER);

            //drag & drop
            JLayeredPane layeredPane = frame.getLayeredPane();

            Zoom zoomHandler = new Zoom(gridPanel);
            gridPanel.setZoom(zoomHandler);

            //Hover
            gui.MeubleHoverHandler hover = new gui.MeubleHoverHandler(controleur, zoomHandler, gridPanel);
            //Inputs.selectionManager select = new Inputs.selectionManager(salle, controleur, new Zoom(gridPanel), gridPanel);
            gridPanel.addMouseMotionListener(hover);
            //gridPanel.addMouseListener(select);

            //Selection
            Inputs.selectionManager select = new Inputs.selectionManager(salle, controleur, zoomHandler, gridPanel);
            gridPanel.addMouseListener(select);

            //Deplacer meuble
            gui.MeubleMoveDragHandler moveHandler = new gui.MeubleMoveDragHandler(
                    gridPanel, controleur, zoomHandler, layeredPane, hover
            );
            gridPanel.addMouseListener(moveHandler);
            gridPanel.addMouseMotionListener(moveHandler);
            //gridPanel.addMouseListener(zoomHandler);
            //gridPanel.addMouseMotionListener(zoomHandler);


            // Creation et affichage du panneau d'edition des meubles sur la droite
            gui_panneauEdition guiPanneauEdition = new gui_panneauEdition(controleur, gridPanel, layeredPane);
            frame.add(guiPanneauEdition,BorderLayout.WEST);

            gui.dragController controllerDrag = new gui.dragController(guiPanneauEdition,controleur,gridPanel,
                    layeredPane, zoomHandler);


            //Menu
            JMenuBar menuBar = createMenuBar();
            frame.setJMenuBar(menuBar);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
        });
    }
}

