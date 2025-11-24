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

            //Hover
            gui.MeubleHoverHandler hover = new gui.MeubleHoverHandler(controleur, new Zoom(gridPanel), gridPanel);
            Inputs.selectionManager select = new Inputs.selectionManager(salle, controleur, new Zoom(gridPanel), gridPanel);
            gridPanel.addMouseMotionListener(hover);
            gridPanel.addMouseListener(select);

            //drag & drop
            JLayeredPane layeredPane = frame.getLayeredPane();


            // Creation et affichage du panneau d'edition des meubles sur la droite
            gui_panneauEdition guiPanneauEdition = new gui_panneauEdition(controleur, gridPanel, layeredPane);
            frame.add(guiPanneauEdition,BorderLayout.WEST);

            gui.dragController controllerDrag = new gui.dragController(guiPanneauEdition,controleur,gridPanel,
                    layeredPane, new Zoom(gridPanel));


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

