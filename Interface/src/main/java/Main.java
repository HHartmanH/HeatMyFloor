import gui.GridPanel;
import gui.gui_HeatMyFloor;
import static gui.gui_HeatMyFloor.createMenuBar;

import Domaine.Nodes;
import Domaine.SalleDeBain;

import javax.swing.JFrame;
import javax.swing.*;
import java.awt.*;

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


            GridPanel gridPanel = new GridPanel(new SalleDeBain(10, 10));
            gridPanel.setPreferredSize(new Dimension(850, 0));
            frame.add(gridPanel, BorderLayout.EAST);



            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

}

