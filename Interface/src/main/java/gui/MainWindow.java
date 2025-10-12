package gui;

import javax.swing. *;
import java.awt.*;


public class MainWindow extends JFrame {

    public MainWindow() {
        initComponents();
    }

    private void initComponents() {

        //Dimension des boutons
        Dimension tailleBouton = new Dimension(200, 30);

        //Groupe de boutons et menus

        //Menu utilitaire en haut de la page
        utilGeneralMenuBar = new JMenuBar();
        fileMenu = new JMenu("Fichier");
        saveMenuItem = new JMenuItem("Sauvegarder");
        chargerMenuItem = new JMenuItem("Charger");
        PNGMenuItem = new JMenuItem("Exporter");
        fileMenu.add(saveMenuItem);
        fileMenu.add(chargerMenuItem);
        fileMenu.add(PNGMenuItem);

        editMenu = new JMenu("Edit");
        undoButton = new JMenuItem("Undo");
        redoButton = new JMenuItem("Redo");
        editMenu.add(undoButton);
        editMenu.add(redoButton);

        utilGeneralMenuBar.add(fileMenu);
        utilGeneralMenuBar.add(editMenu);


        //Options de meubles
        meublesOptionsButtons = new  ButtonGroup();
        toiletteButton = new  JToggleButton("Toilette");
        doucheButton = new  JToggleButton("Douche");
        vaniteButton = new  JToggleButton("Vanite");
        lavaboButton = new  JToggleButton("Lavabo");
        bainButton = new  JToggleButton("Bain");
        armoireButton = new  JToggleButton("Armoire");


        meublesOptionsButtons.add(toiletteButton);
        meublesOptionsButtons.add(doucheButton);
        meublesOptionsButtons.add(vaniteButton);
        meublesOptionsButtons.add(lavaboButton);
        meublesOptionsButtons.add(bainButton);
        meublesOptionsButtons.add(armoireButton);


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
        placerFilsButton = new  JToggleButton("Placer");
        modifFilsButton = new  JToggleButton("Modifier");

        filsOptionsButtons.add(placerFilsButton);
        filsOptionsButtons.add(modifFilsButton);

        //Options du menu Modifier dans menu fils
        filsModifButtons = new  ButtonGroup();
        deplMembraneButton =  new  JToggleButton();
        deplfilsButton = new  JToggleButton();

        filsModifButtons.add(deplMembraneButton);
        filsModifButtons.add(deplfilsButton);



        //Panneau des 3 menus utilitaires principaux
        conteneurMenuUtil = new JSplitPane();
        tabbedUtilMenu = new  JTabbedPane();
        piecePanel = new JPanel();
        elementsPanel = new JPanel(new java.awt.BorderLayout());
        filsPanel = new JPanel();

        tabbedUtilMenu.setPreferredSize(new Dimension(250, 600));

        tabbedUtilMenu.addTab("Pièce", piecePanel);
        tabbedUtilMenu.addTab("Éléments", elementsPanel);
        tabbedUtilMenu.addTab("Fils", filsPanel);

        conteneurMenuUtil.setLeftComponent(tabbedUtilMenu);

        //Panneau des 2 options d'éléments mobiles
        elementsOptions = new JTabbedPane();
        chauffantTab = new JPanel();
        meubleTab = new JPanel();

        chauffantTab.add(calorifereButton);
        chauffantTab.add(secheServButton);
        chauffantTab.add(plintheButton);
        chauffantTab.add(convecteurButton);
        chauffantTab.setLayout(new BoxLayout(chauffantTab, BoxLayout.Y_AXIS));

        /*  Section fournie par ChatGPT - 2025-10-12
            Permet d'agrandir et de centrer les boutons de chaque élément chauffant
         */
        for (AbstractButton b : new AbstractButton[]{
                calorifereButton, secheServButton, plintheButton, convecteurButton}) {

            b.setMaximumSize(new Dimension(250, 30));
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            chauffantTab.add(b);
            chauffantTab.add(Box.createVerticalStrut(5));
        }
        //****************************************

        meubleTab.add(toiletteButton);
        meubleTab.add(doucheButton);
        meubleTab.add(vaniteButton);
        meubleTab.add(lavaboButton);
        meubleTab.add(bainButton);
        meubleTab.add(armoireButton);
        meubleTab.setLayout(new BoxLayout(meubleTab, BoxLayout.Y_AXIS));

        /*  Section fournie par ChatGPT - 2025-10-12
            Permet d'agrandir et de centrer les boutons de chaque éléments chauffants
         */
        for (AbstractButton b : new AbstractButton[]{
                toiletteButton, doucheButton, vaniteButton,
                lavaboButton, bainButton, armoireButton}) {

            b.setMaximumSize(new Dimension(250, 30)); // taille fixe max
            b.setAlignmentX(Component.CENTER_ALIGNMENT); // centrer horizontalement
            meubleTab.add(b);
            meubleTab.add(Box.createVerticalStrut(5)); // espace entre les boutons
        }
        //****************************************

        elementsPanel.add(elementsOptions, BorderLayout.CENTER);

        elementsOptions.addTab("Meubles", meubleTab);
        elementsOptions.addTab("Chauffants", chauffantTab);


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
    private  ButtonGroup filsOptionsButtons;
    private  ButtonGroup filsModifButtons;
    private  JMenuItem saveMenuItem;
    private  JMenuItem chargerMenuItem;
    private  JMenuItem PNGMenuItem;
    private  JPanel piecePanel;
    private  JPanel elementsPanel;
    private  JPanel filsPanel;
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
    private  JPanel mainPanel;
    private  JSplitPane conteneurMenuUtil;
    private  JTabbedPane tabbedUtilMenu;
    private JTabbedPane elementsOptions;
    private JPanel meubleTab;
    private JPanel chauffantTab;
    private JMenuItem undoButton;
    private JMenuItem redoButton;
    private JMenu editMenu;
}
