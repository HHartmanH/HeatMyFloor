package gui;


import Domaine.ElementMobile;
import javax.swing.*;
import Domaine.SalleDeBain;
import Domaine.Point;


import java.awt.*;

public class gui_HeatMyFloor {

    public JPanel getHeatMyFloor() {
        return HeatMyFloor;
    }

    /**
     * Section fournie par ChatGPT - 2025-10-12
     * Permet d'afficher un JMenu compatible avec le plugin Swing UI Designer
     */
    public static JMenuBar createMenuBar() {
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

    private JPanel HeatMyFloor;
    private JTabbedPane tabbedPane1;
    private JTabbedPane tabbedPane2;
    private JTabbedPane tabbedPane3;
    private JTabbedPane tabbedPane4;

    //Bouton toilette
    private JButton toiletteButton;

    public JButton getToiletteButton() {
        return toiletteButton;
    }

    ;

    private JButton lavaboButton;

    public JButton getLavaboButton() {
        return lavaboButton;
    }

    private JButton doucheButton;

    public JButton getDoucheButton() {
        return doucheButton;
    }

    private JButton bainButton;

    public JButton getBainButton() {
        return bainButton;
    }

    private JButton vanitéButton;

    public JButton getVaniteButton() {
        return vanitéButton;
    }

    private JButton armoireButton;

    public JButton getArmoireButton() {
        return armoireButton;
    }

    private JButton calorifèreButton;

    public JButton getCalorifereButton() {
        return calorifèreButton;
    }

    private JButton sècheServietteButton;

    public JButton getSecheServietteButton() {
        return sècheServietteButton;
    }

    private JButton plintheButton;

    public JButton getPlintheButton() {
        return plintheButton;
    }

    private JButton convecteurButton;

    public JButton getConvecteurButton() {
        return convecteurButton;
    }

    private JButton comptoirButton;

    public JButton getComptoirButton() {
        return comptoirButton;
    }

    private JTextField textField3; //Longueur piece
    private JTextField textField1; //largeur piece
    private JButton tracerLesMursButton;
    private JButton modifierLesMursButton;
    private JButton placerLeThermostatButton;
    private JTextField textField2;
    private JTextField textField4;


    private JButton déplacerLaMembraneButton;
    private JButton déplacerLeFilsButton;
    private JTextField textField5;
    private JButton apply;
    private JMenuBar utilGeneralMenuBar;
    private JMenu fileMenu;
    private JMenuItem saveMenuItem;
    private JMenuItem chargerMenuItem;
    private JMenuItem PNGMenuItem;
    private JMenuItem undoButton;
    private JMenuItem redoButton;
    private JMenu editMenu;

//    public void connecterSalle(Domaine.SalleDeBain salle, gui.GridPanel gridPanel) {
//        apply.addActionListener(e -> {
//            try {
//                int longueur = Integer.parseInt(textField3.getText().trim()); // Longueur
//                int largeur = Integer.parseInt(textField1.getText().trim());  // Largeur
//
//                boolean ok = salle.redimensionner(largeur, longueur);
//                if (!ok) {
//                    JOptionPane.showMessageDialog(null,
//                            "Redimension impossible : un meuble dépasserait la nouvelle zone.",
//                            "Erreur", JOptionPane.ERROR_MESSAGE);
//                } else {
//                    gridPanel.repaint();
//                }
//            } catch (NumberFormatException ex) {
//                JOptionPane.showMessageDialog(null,
//                        "Veuillez entrer des nombres valides.",
//                        "Entrée invalide", JOptionPane.WARNING_MESSAGE);
//            }
//        });
//    }
}