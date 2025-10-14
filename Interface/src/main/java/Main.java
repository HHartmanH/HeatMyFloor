import gui.GridPanel;
import gui.gui_HeatMyFloor;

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

            JMenuBar menuBar = createMenuBar();
            frame.setJMenuBar(menuBar);

            frame.add(mainWindow.getHeatMyFloor(), BorderLayout.CENTER);


            GridPanel gridPanel = new GridPanel();
            gridPanel.setPreferredSize(new Dimension(850, 0));
            frame.add(gridPanel, BorderLayout.EAST);



            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

        /**  Section fournie par ChatGPT - 2025-10-12
         * Permet d'afficher un JMenu compatible avec le plugin Swing UI Designer
         */
        private static JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Fichier");
        JMenuItem saveMenuItem = new JMenuItem("Sauvegarder");
        JMenuItem chargerMenuItem = new JMenuItem("Charger");
        JMenuItem pngMenuItem = new JMenuItem("Exporter");
        fileMenu.add(saveMenuItem);
        fileMenu.add(chargerMenuItem);
        fileMenu.add(pngMenuItem);

        JMenu editMenu = new JMenu("Edit");
        JMenuItem undoButton = new JMenuItem("Undo");
        JMenuItem redoButton = new JMenuItem("Redo");
        editMenu.add(undoButton);
        editMenu.add(redoButton);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);

        return menuBar;
        }
        //Fin de ChatGPT



}

