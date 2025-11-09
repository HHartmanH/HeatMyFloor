import Domaine.Meublier;
import Inputs.Zoom;
import gui.GridPanel;
import gui.gui_HeatMyFloor;
import static gui.gui_HeatMyFloor.createMenuBar;

import Domaine.SalleDeBain;
import Domaine.ElementMobile;
import Domaine.Point;
import Domaine.Controleur;

import javax.swing.JFrame;
import javax.swing.*;
import java.awt.*;
import java.util.List;


/*
La classe Main a été inspirée en grande partie de la classe main tirée du
tutoriel pour utiliser Maven sur le Wiki du cours
*/

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            gui_HeatMyFloor mainWindow = new gui_HeatMyFloor();
            JFrame frame = new JFrame("Heat My Floor");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());

            //Menu
            JMenuBar menuBar = createMenuBar();
            frame.setJMenuBar(menuBar);

            frame.add(mainWindow.getHeatMyFloor(), BorderLayout.CENTER);

            Point Position_douche = new Point(0,0);
            //Point Position_bain = new Point(23,5);
            ElementMobile armoire = new ElementMobile(Position_douche,Meublier.DOUCHE);

            //Test création de la salle de bain + ajouter meuble avec le controleur
            Controleur controleur = new Controleur();
            SalleDeBain salle = controleur.createSalleDeBain(50,50);
            GridPanel gridPanel = new GridPanel(salle);
            mainWindow.connecterSalle(salle, gridPanel);
            //controleur.ajouterMeuble(0, 0, Meublier.DOUCHE);
            controleur.ajouterMeuble(47, 47, Meublier.BAIN);
            //controleur.ajouterMeuble(0, 47, Meublier.VANITE);
            //controleur.ajouterMeuble(47, 0, Meublier.PLINTHE);
            controleur.deplacerMeuble(armoire, 25, 25);

            /*
            //SalleDeBain salle = new SalleDeBain(50, 50);
            //ElementMobile bain   = new ElementMobile(Position_bain, Meublier.BAIN);


            //salle.placerMeuble(douche);
            //salle.placerMeuble(bain);
            List<ElementMobile> meubles = salle.getMeubles();

            System.out.println("Nombre de meubles dans la salle : " + meubles.size());

            for (ElementMobile meuble : meubles) {
                meuble.showInfoMeuble();
            };
            */
            gridPanel.setPreferredSize(new Dimension(850, 0));
            frame.add(gridPanel, BorderLayout.EAST);


            //Hover
            gui.MeubleHoverHandler hover = new gui.MeubleHoverHandler(salle, new Zoom(gridPanel), gridPanel);
            gridPanel.addMouseMotionListener(hover);

            //drag & drop
            JLayeredPane layeredPane = frame.getLayeredPane();
            gui.dragController controller = new gui.dragController(mainWindow,salle,gridPanel,
                    layeredPane, new Zoom(gridPanel));

            mainWindow.getToiletteButton().addMouseListener(controller);
            mainWindow.getToiletteButton().addMouseMotionListener(controller);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        });
    }

}

