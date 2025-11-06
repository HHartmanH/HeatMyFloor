package gui;

import javax.swing.*;



public class gui_HeatMyFloor {
    public JPanel getHeatMyFloor() {
        return HeatMyFloor;
    }

    /**  Section fournie par ChatGPT - 2025-10-12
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
    };

    private JButton lavaboButton;
    private JButton doucheButton;
    private JButton bainButton;
    private JButton vanitéButton;
    private JButton armoireButton;
    private JButton calorifèreButton;
    private JButton sècheServietteButton;
    private JButton plintheButton;
    private JButton convecteurButton;
    private JTextField textField3;
    private JTextField textField1;
    private JButton tracerLesMursButton;
    private JButton modifierLesMursButton;
    private JButton placerLeThermostatButton;
    private JTextField textField2;
    private JTextField textField4;
    private JButton déplacerLaMembraneButton;
    private JButton déplacerLeFilsButton;
    private JTextField textField5;
    private JButton comptoirButton;
    private  JMenuBar utilGeneralMenuBar;
    private  JMenu fileMenu;
    private  JMenuItem saveMenuItem;
    private  JMenuItem chargerMenuItem;
    private  JMenuItem PNGMenuItem;
    private JMenuItem undoButton;
    private JMenuItem redoButton;
    private JMenu editMenu;

}

