package gui;

import javax.swing. *;
import java.awt.*;


public class MainWindow extends JFrame {

    public MainWindow() {
        initComponents();
    }



    private void initComponents() {

        //Groupe de boutons et menus

        //Menu utilitaire en haut de la page
        utilGeneralMenuBar = new JMenuBar();
        fileMenu = new JMenu();
        saveMenuItem = new JMenuItem();
        chargerMenuItem = new JMenuItem();
        PNGMenuItem = new JMenuItem();

        fileMenu.setText("Fichier");
        fileMenu.add(saveMenuItem);
        fileMenu.add(chargerMenuItem);
        fileMenu.add(PNGMenuItem);

        utilGeneralMenuBar.add(fileMenu);

        //Options de chauffants
        chauffantsOptionsButtons = new ButtonGroup();
        calorifereButton = new JToggleButton("Calorifère");
        secheServButton = new JToggleButton("Sèche-serviette");
        plintheButton = new JToggleButton("Plinthe");
        convecteurButton = new JToggleButton("Convecteur");

        chauffantsOptionsButtons.add(calorifereButton);
        chauffantsOptionsButtons.add(secheServButton);
        chauffantsOptionsButtons.add(plintheButton);
        chauffantsOptionsButtons.add(convecteurButton);

        //Menu placer ou modifier fils
        filsOptionsButtons = new  ButtonGroup();
        placerFilsButton = new  JToggleButton();
        modifFilsButton = new  JToggleButton();

        filsOptionsButtons.add(placerFilsButton);
        filsOptionsButtons.add(modifFilsButton);

        //Options du menu Modifier dans menu fils
        filsModifButtons = new  ButtonGroup();
        deplMembraneButton =  new  JToggleButton("Déplacer la membrane");
        deplfilsButton = new  JToggleButton("Déplacer le fil");

        filsModifButtons.add(deplMembraneButton);
        filsModifButtons.add(deplfilsButton);

        //Panneau des 3 menus utilitaires principaux
        conteneurMenuUtil = new JSplitPane();
        tabbedUtilMenu = new  JTabbedPane();
        piecePanel = new JPanel();
        elementsPanel = new JPanel();
        filsPanel = new JPanel(new BorderLayout());

        tabbedUtilMenu.addTab("Pièce", piecePanel);
        tabbedUtilMenu.addTab("Éléments", elementsPanel);
        tabbedUtilMenu.addTab("Fils", filsPanel);

        conteneurMenuUtil.setLeftComponent(tabbedUtilMenu);

        //Panneau des 2 options d'éléments mobiles
        elementsOptions = new JTabbedPane();
        chauffantTab = new JPanel();
        meubleTab = new JPanel();

        elementsOptions.addTab("Meubles", meubleTab);
        elementsOptions.addTab("Chauffants", chauffantTab);

        /**
         * @file MainWindow.java
         * @brief Fenêtre utilitaire permettant d'afficher les options de fils
         *
         */
        filsOptions = new JTabbedPane();
        placerFilsTab = new JPanel();
        modifieFilsTab = new JPanel();

        filsOptions.addTab("Placer", placerFilsTab);
        filsOptions.addTab("Modifié", modifieFilsTab);

        filsPanel.add(filsOptions, BorderLayout.CENTER);

        filsPlacerOptionsButton = new ButtonGroup();
        thermostatButton = new JToggleButton("Placer thermostat");







        //Fenetre principale
        mainPanel = new JPanel(new java.awt.BorderLayout());
        setTitle("HeatMyFloor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel.add(utilGeneralMenuBar, java.awt.BorderLayout.NORTH);
        mainPanel.add(conteneurMenuUtil, java.awt.BorderLayout.CENTER);


        setContentPane(mainPanel);
        pack();

    }

    //Déclaration des variables qui représentent les composantes de la fenêtre principale
    private  JMenuBar utilGeneralMenuBar;
    private  JMenu fileMenu;
    private  ButtonGroup meublesOptionsButtons;
    private  ButtonGroup chauffantsOptionsButtons;
    private  JMenuItem saveMenuItem;
    private  JMenuItem chargerMenuItem;
    private  JMenuItem PNGMenuItem;
    private  JPanel piecePanel;
    private  JPanel elementsPanel;
    private  JToggleButton toiletteButton;
    private  JToggleButton doucheButton;
    private  JToggleButton vaniteButton;
    private  JToggleButton lavaboButton;
    private  JToggleButton bainButton;
    private  JToggleButton armoireButton;
    private  JToggleButton calorifereButton;
    private  JToggleButton secheServButton;
    private  JToggleButton plintheButton;
    private  JToggleButton convecteurButton;
    private  JToggleButton placerFilsButton;
    private  JToggleButton modifFilsButton;
    private  JToggleButton deplMembraneButton;
    private  JToggleButton deplfilsButton;

    //Panel fils
    private  JPanel filsPanel;
    private  JPanel placerFilsTab;
    private  JPanel modifieFilsTab;
    private JTabbedPane filsOptions;

            //Button fils
            private  ButtonGroup filsPlacerOptionsButton;
            private  ButtonGroup filsOptionsButtons;
            private  ButtonGroup filsModifButtons;
            private  JToggleButton thermostatButton;
    private  JPanel mainPanel;
    private  JSplitPane conteneurMenuUtil;
    private  JTabbedPane tabbedUtilMenu;
    private JTabbedPane elementsOptions;
    private JPanel meubleTab;
    private JPanel chauffantTab;
}
