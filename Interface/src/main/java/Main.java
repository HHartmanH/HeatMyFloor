import Domaine.Meublier;
import gui.GridPanel;
import gui.gui_HeatMyFloor;
import static gui.gui_HeatMyFloor.createMenuBar;

import Domaine.Nodes;
import Domaine.SalleDeBain;
import Domaine.elementMobile;

import javax.swing.JFrame;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;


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

            SalleDeBain salle = new SalleDeBain(50, 50);
            elementMobile douche = new elementMobile(Meublier.DOUCHE);
            elementMobile bain   = new elementMobile(Meublier.BAIN);

            salle.placerMeuble(douche, 1, 1);
            salle.placerMeuble(bain, 23, 5);
            List<elementMobile> meubles = salle.getMeubles();

            System.out.println("Nombre de meubles dans la salle : " + meubles.size());

            for (elementMobile meuble : meubles) {
                System.out.println("Meuble : " + meuble.getMeuble() +
                        ", position : (" + meuble.getX() + "," + meuble.getY() + ")");
            };


            GridPanel gridPanel = new GridPanel(salle);


            gridPanel.setPreferredSize(new Dimension(850, 0));
            frame.add(gridPanel, BorderLayout.EAST);



            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        });
    }

}

