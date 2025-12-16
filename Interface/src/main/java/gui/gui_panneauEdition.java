package gui;

import Controleur.Controleur;
import Domaine.ElementMobile;
import Domaine.Meublier;
import DomaineDTO.DrainDTO;
import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;
import Inputs.ErreurLabel;
import Memoire.SauvegardeSalleDeBain;
import Memoire.Historique;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.io.File;

public class gui_panneauEdition extends JPanel
{
    private final Controleur controleur;
    private final JLayeredPane layeredPane;
    private final GridPanel gridPanel;
    private ErreurLabel erreurLabel;
    private FormeIrreguliereHandler formeHandler;
    private final Historique historique;


    //Champs communs “Opérations sur la sélection” (pour drains et meubles)
    private final JTextField tfMoveX = new JTextField("9\"", 4);
    private final JTextField tfMoveY = new JTextField("5\"", 4);
    private final JTextField tfResizeW = new JTextField("8\"", 4);
    private final JTextField tfResizeL = new JTextField("6\"", 4);
    private final JTextField tfResizeDiam = new JTextField("", 4);
    private final JTextField tfnewPositionDrainX = new JTextField("9\"", 4);
    private final JTextField tfnewPositionDrainY = new JTextField("9\"", 4);
    private final JTextField tfnewDiametreDrain = new JTextField("9\"", 4);
    private final JTextField tfLargeurPieceReg = new JTextField("8\"", 4);
    private final JTextField tfLongueurPieceReg = new JTextField("8\"", 4);



    //Boutons de meubles
    private JButton toiletteButton;
    private JButton lavaboButton;
    private JButton doucheButton;
    private JButton bainButton;
    private JButton vaniteButton;
    private JButton armoireButton;
    private JButton calorifereButton;
    private JButton secheServietteButton;
    private JButton convecteurButton;
    private JButton comptoirButton;

    //Contenu de la barre du menu
    private JMenuBar utilGeneralMenuBar;
    private  JMenu fileMenu;
    private  JMenuItem saveMenuItem;
    private JMenuItem chargerMenuItem;
    private JMenuItem PNGMenuItem;
    private JMenuItem undoButton;
    private JMenuItem redoButton;
    private JMenu editMenu;
    private JButton apply;

    //Longeur et largeur de la pièce
    private JTextField textField3; //Longueur piece
    private JTextField textField1;


    // Entrées de texte pour redimension pièce (impérial)
    private final JTextField tfRoomLargeur = new JTextField("", 6);
    private final JTextField tfRoomLongueur = new JTextField("", 6);
    private final JTextField tfScaleX = new JTextField("1.0", 4);
    private final JTextField tfScaleY = new JTextField("1.0", 4);

    // Entréees de texte pour le thermostat
    private JTextField tfThermostatPositionX = new JTextField("", 6);
    private JTextField tfThermostatPositionY = new JTextField("", 6);
    private JButton deplacerThermostat;
    private JButton placerThermostat;

    // Entrée pour la longeur du fil
    private JTextField longeurFil = new JTextField("", 6);
    private JTextField espaceIntersections = new JTextField("", 6);


    /**
     * Constructeur de la classe gui_panneauEdition
     * @param controleur l'objet controleur utilisé pour effectuer les différentes opérations
     * @param grid la grille affichée représentant la salle de bain
     * @param layeredPane permet de faire fonctionner le drag and drop
     */
    public gui_panneauEdition(Controleur controleur,
                             GridPanel grid,
                             JLayeredPane layeredPane,
                              ErreurLabel erreurLabel,
                              FormeIrreguliereHandler formeHandler,
                              Memoire.Historique historique)
    {
        super(new BorderLayout());
        this.controleur = controleur;
        this.gridPanel = grid;
        this.layeredPane = layeredPane;
        this.erreurLabel = erreurLabel;
        this.formeHandler = formeHandler;
        this.historique = historique;

        utilGeneralMenuBar = createMenuBar();
        add(utilGeneralMenuBar, BorderLayout.NORTH);
        brancherActionsMenu(utilGeneralMenuBar,this,controleur,()->{gridPanel.revalidate();gridPanel.repaint();},gridPanel,this.historique);

        setPreferredSize(new Dimension(320, 0));

        JTabbedPane tabs = new JTabbedPane();

        //Onglet 1 : Panneau d`édition
        JPanel elementsRoot = new JPanel(new BorderLayout(0, 8));
        JTabbedPane subElement = new JTabbedPane();

        // Map des tailles par défaut: {nom -> [w,l]}
        Map<String,int[]> SANS_DRAIN = new LinkedHashMap<>();
        SANS_DRAIN.put("Comptoir",       new int[]{3,3});
        SANS_DRAIN.put("Armoire",        new int[]{3,3});
        SANS_DRAIN.put("Sèche-serviette",new int[]{3,1});
        SANS_DRAIN.put("Plinthe",        new int[]{4,1});
        SANS_DRAIN.put("Convecteur",     new int[]{3,1});
        SANS_DRAIN.put("Calorifère",     new int[]{3,1});

        Map<String,int[]> AVEC_DRAIN = new LinkedHashMap<>();
        AVEC_DRAIN.put("Douche",  new int[]{3,3});
        AVEC_DRAIN.put("Bain",    new int[]{3,3});
        AVEC_DRAIN.put("Lavabo",  new int[]{2,2});
        AVEC_DRAIN.put("Toilette",new int[]{2,3});
        AVEC_DRAIN.put("Vanité",   new int[]{3,2});


        //Section assistée par Chat GPT pour réorgnaiser l'affichage de l'interface
        JComponent sansDrainPanneauEdit = makeElementsSubTab("Sans drain", SANS_DRAIN);
        JComponent avecDrainPanneauEdit = makeElementsSubTab("Avec drain", AVEC_DRAIN);

        JComponent sansDrainDrag = panneauMeubleSD();
        JComponent avecDrainDrag = panneauMeubleAD();

        JPanel sansDrainTab = new JPanel(new BorderLayout(0,8));
        sansDrainTab.add(sansDrainPanneauEdit, BorderLayout.NORTH);
        sansDrainTab.add(sansDrainDrag, BorderLayout.CENTER);

        JPanel avecDrainTab = new JPanel(new BorderLayout(0,8));
        avecDrainTab.add(avecDrainPanneauEdit, BorderLayout.NORTH);
        avecDrainTab.add(avecDrainDrag, BorderLayout.CENTER);

        subElement.addTab("Meubles sans drain", sansDrainTab);
        subElement.addTab("Meubles avec drain", avecDrainTab);

        elementsRoot.add(buildSelectionOpsPanelMeuble(), BorderLayout.NORTH);
        elementsRoot.add(subElement, BorderLayout.CENTER);
        // fin chatGPT

        tabs.addTab("Éléments", elementsRoot);
        tabs.addTab("Membrane", buildMembranePanel());

        //Onglet pour le fil et le thermostat
        JPanel elementsThermostatFil = new JPanel(new BorderLayout(0, 8));
        elementsThermostatFil.add(buildThermostatPanel(), BorderLayout.NORTH);
        tabs.addTab("Fil + Thermostat", elementsThermostatFil);

        add(tabs, BorderLayout.CENTER);
    }

    /**
     * @brief Sert à construire le panneau contenant les options liées a pieceReg
     * @return un Jcomponent qui représente le panneau
     */
    private JComponent buildPiecePanel() {
        JPanel piecePanel = new JPanel();
        piecePanel.setLayout(new BoxLayout(piecePanel, BoxLayout.Y_AXIS));

        JPanel largeurPiece = new JPanel(new GridLayout(0,2,6,6));
        JPanel longueurPiece = new JPanel(new GridLayout(0,2,6,6));

        largeurPiece.add(new JLabel("Largeur :"));
        largeurPiece.add(tfLargeurPieceReg);
        longueurPiece.add(new JLabel("Longueur :"));
        longueurPiece.add(tfLongueurPieceReg);

        JButton bCreerPieceReg = new JButton("Créer PièceReg");
        bCreerPieceReg.addActionListener(e -> {
            try {
                controleur.createSalleDeBain(imperial(tfLargeurPieceReg,false), imperial(tfLargeurPieceReg, false));
                gridPanel.repaint();

            }catch(NumberFormatException ex) { msg("Entrées non-valides");}
        });
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row1.add(largeurPiece); row1.add(bCreerPieceReg);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row3.add(longueurPiece); row3.add(bCreerPieceReg);
        piecePanel.add(row1);
        piecePanel.add(row3);

        piecePanel.add(Box.createVerticalStrut(10)); // Un peu d'espace
        piecePanel.add(separator("Redimensionnement"));

        // Appel du redimensionnement imperial
        buildResizeRoomPanelImperial();

        JPanel rowCable = new JPanel(new FlowLayout(FlowLayout.CENTER));
        //   rowCable.add(bGenererCable);
        rowCable.add(buildResizeRoomPanelImperial());
        piecePanel.add(rowCable);

        return piecePanel;
    }

    private JComponent buildPieceIrregPanel() {

        JPanel pieceIrregPanel = new JPanel();
        pieceIrregPanel.setLayout(new BoxLayout(pieceIrregPanel, BoxLayout.Y_AXIS));

        JButton bFormeIrreguliere = new JButton("Créer forme irrégulière");
        bFormeIrreguliere.addActionListener(e -> {
            if (formeHandler != null) {
                formeHandler.reinitialiser();
                formeHandler.setModeActif(true);
                gridPanel.requestFocusInWindow();
            }
        });

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row1.add(bFormeIrreguliere);
        pieceIrregPanel.add(row1);

        return pieceIrregPanel;
    }

    private JComponent buildFormulaireMembrane(){
        JPanel formMembranePanel = new JPanel();
        formMembranePanel.setLayout(new BoxLayout(formMembranePanel, BoxLayout.Y_AXIS));

        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        JTextField tfSpacing = new JTextField("4", 4);
        JTextField tfOffX    = new JTextField("0", 4);
        JTextField tfOffY    = new JTextField("0", 4);
        JTextField tfOx      = new JTextField("0", 4);
        JTextField tfOy      = new JTextField("0", 4);
        JTextField tfMw      = new JTextField(String.valueOf(controleur.getSalleDeBain().getWitdh()), 4);
        JTextField tfMl      = new JTextField(String.valueOf(controleur.getSalleDeBain().getLength()), 4);

        form.add(new JLabel("Espacement (po) :")); form.add(tfSpacing);
        form.add(new JLabel("Décalage X (po) :")); form.add(tfOffX);
        form.add(new JLabel("Décalage Y (po) :")); form.add(tfOffY);
        form.add(new JLabel("Origine X (case) :")); form.add(tfOx);
        form.add(new JLabel("Origine Y (case) :")); form.add(tfOy);
        form.add(new JLabel("Largeur nappe (cases) :")); form.add(tfMw);
        form.add(new JLabel("Longueur nappe (cases) :")); form.add(tfMl);



        JButton bApply = new JButton("Appliquer");
        form.add(bApply);
        bApply.addActionListener(e -> {
            try {
                int spacing = Integer.parseInt(tfSpacing.getText().trim());
                int offX    = Integer.parseInt(tfOffX.getText().trim());
                int offY    = Integer.parseInt(tfOffY.getText().trim());
                int ox      = Integer.parseInt(tfOx.getText().trim());
                int oy      = Integer.parseInt(tfOy.getText().trim());
                int mw      = Integer.parseInt(tfMw.getText().trim());
                int ml      = Integer.parseInt(tfMl.getText().trim());

                boolean ok=controleur.setMembrane(spacing, offX, offY, ox, oy, mw, ml);
                if (!ok) {
                    msg("""
        Membrane invalide :
        • Elle doit rester entièrement dans la pièce, et
        • Conserver ≥ 3″ de bord interne tout autour.
        Réduisez d’abord la membrane (largeur/longueur) puis déplacez-la.
        """);
                }
                controleur.regenMembrane();
                gridPanel.repaint();

            } catch (NumberFormatException ex) {
                msg("Entrées non valides pour la membrane.");
            }
        });


        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT));


        row.add(form);
        return row;
    }

    private JComponent buildMembranePanel() {
        JPanel root = new JPanel();
        JTabbedPane pieceSubElement = new JTabbedPane();
        JPanel piecePanel = new JPanel(new BorderLayout(0,8));
        JPanel pieceIrrPanel = new JPanel(new BorderLayout(0,8));
        JPanel formulMembranePanel = new JPanel(new BorderLayout(0,8));
        piecePanel.add(buildPiecePanel(), BorderLayout.NORTH);
        pieceIrrPanel.add(buildPieceIrregPanel(), BorderLayout.NORTH);
        formulMembranePanel.add(buildFormulaireMembrane(), BorderLayout.NORTH);
        pieceSubElement.add("Pièce Régulière",piecePanel);
        pieceSubElement.add("Pièce Irrégulière",pieceIrrPanel);
        pieceSubElement.add("Membrane",formulMembranePanel);

        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.add(Box.createVerticalStrut(8));
        root.add(pieceSubElement, BorderLayout.NORTH);
        root.add(Box.createVerticalStrut(6));
        root.add(Box.createVerticalGlue());
        return root;
    }
    /**
     * @brief Fonction utilitaire permettant de créer les boutons des meubles avec leur icône
     * @param imagePath un String représentant le chemin d'accès pour l'icône du bouton
     * @param nomBouton un String représentant le nom du bouton (affiché dessus)
     * @return un objet Jbutton qui représente le bouton
     */
    private JButton creerBoutonsMobiles(String imagePath, String nomBouton){

        ImageIcon icone = new ImageIcon(imagePath);
        Image scaled = icone.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
        ImageIcon iconeScaled = new ImageIcon(scaled);

        JButton bouton = new JButton(nomBouton, iconeScaled);
        bouton.setPreferredSize(new Dimension(100,100));

        bouton.setHorizontalTextPosition(SwingConstants.CENTER);
        bouton.setVerticalTextPosition(SwingConstants.BOTTOM);

        return bouton;
    }

    /**
     * @brief Sert à construire le panneau contenant les options liées au thermostat (potentiellement le même que le fil)
     * @return un Jcomponent qui représente le panneau
     */
    private JComponent buildThermostatPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(separator("Opérations sur le thermostat"));

        JPanel coordThermostatRow1 = new JPanel(new GridLayout(0,2,6,6));
        JPanel coordThermostatRow2 = new JPanel(new GridLayout(0,2,6,6));

        coordThermostatRow1.add(new JLabel("Position X :"));
        coordThermostatRow1.add(tfThermostatPositionX);
        coordThermostatRow2.add(new JLabel("Position Y :"));
        coordThermostatRow2.add(tfThermostatPositionY);

        JButton bPlacerT = new JButton("Placer le thermostat");
        bPlacerT.addActionListener(e -> {
            try {
                boolean ok = controleur.ajouterMeuble("THERMOSTAT", imperial(tfThermostatPositionX, false), imperial(tfThermostatPositionY, false), 2, 2);

                if (!ok) {
                    erreurLabel.afficherErreur("Le thermostat ne peut pas être positionner à cet endroit.");
                } else {
                    historique.capturerEtat();
                    gridPanel.repaint();
                }
            }catch(NumberFormatException ex) { msg("Entrées non-valides");}
        });

        JButton bMoveThermostat = new JButton("Déplacer Thermostat");
        bMoveThermostat.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();

            if (meuble == null) { msg("Cliquez d'abord un meuble."); return; }
            try {
                boolean ok = controleur.deplacerMeuble(meuble.getIdDTO(), imperial(tfThermostatPositionX,false), imperial(tfThermostatPositionY,false));

                if (!ok) {msg("Déplacement impossible (hors salle ou zone tampon).");
                } else {
                    historique.capturerEtat();
                    gridPanel.repaint();
                }
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        JButton bDelThermostat = new JButton("Supprimer");
        bDelThermostat.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();
            if (meuble == null) { msg("Clique d'abord sur un thermostat."); return; }

            DrainDTO drain = gridPanel.getDrainCourant();

            boolean ok;
            if (drain != null) {
                ok = controleur.supprimerMeubleDrain(meuble.getIdDTO(), drain.getIdDTO());
            } else {
                ok = controleur.supprimerMeubleDrain(meuble.getIdDTO(), null); // à remplacer si méthode dédiée
            }

            if (ok){
                historique.capturerEtat();
                gridPanel.clearSelection();
                gridPanel.repaint();
            }
        });


        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row1.add(coordThermostatRow1); row1.add(bPlacerT);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row2.add(coordThermostatRow2); row2.add(bMoveThermostat);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row3.add(bDelThermostat);
        panel.add(row1);
        panel.add(row2);
        panel.add(row3);

        panel.add(Box.createVerticalStrut(10)); // Un peu d'espace
        panel.add(separator("Génération du fil"));

        JPanel rowCable = new JPanel(new GridLayout(0,2,6,6));

        rowCable.add(new JLabel("Longeur Fil :"));
        rowCable.add(longeurFil);
        rowCable.add(new JLabel("Distance entre les intersections :"));
        rowCable.add(espaceIntersections);

        JButton bGenererCable = new JButton("Générer Câble Chauffant");
        bGenererCable.addActionListener(e -> {

            controleur.genererFil(imperial(espaceIntersections,false), imperial(longeurFil,false));
            if (controleur.getCheminFil() != null && !controleur.getCheminFil().isEmpty()) {
                historique.capturerEtat();
            }
            gridPanel.repaint();
        });
        rowCable.add(bGenererCable);

        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row4.add(rowCable);
        panel.add(row4);

        return panel;
    }
    /**
     * Permet de construire le panneau des meubles sans drains
     * @return un JComponent représentant le panneau des meubles sans drains
     */
    private JComponent panneauMeubleSD(){

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JTextField tfW = new JTextField("", 6);
        tfW.setPreferredSize(new Dimension(10, 25));

        JTextField tfL = new JTextField("", 6);
        tfL.setPreferredSize(new Dimension(10, 25));

        JPanel BoutonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        armoireButton = creerBoutonsMobiles("Interface/assets/armoire_logo.png", "Armoire");
        comptoirButton = creerBoutonsMobiles("Interface/assets/comptoir_logo.png", "Comptoir");
        calorifereButton =  creerBoutonsMobiles("Interface/assets/calorifere_logo.png", "Calorifère");
        secheServietteButton = creerBoutonsMobiles("Interface/assets/secheServiette_logo.png", "Sèche-serviette");
        convecteurButton = creerBoutonsMobiles("Interface/assets/convecteur_logo.png", "Convecteur");

        BoutonPanel.add(armoireButton);
        BoutonPanel.add(comptoirButton);
        BoutonPanel.add(calorifereButton);
        BoutonPanel.add(secheServietteButton);
        BoutonPanel.add(convecteurButton);

        root.add(inputPanel);
        inputPanel.setMaximumSize(inputPanel.getPreferredSize());

        root.add(BoutonPanel);

        return root;
    }

    /**
     * Permet de construire le panneau des meubles avec drains
     * @return un JComponent représentant le panneau des meubles avec drains
     */
    private JComponent panneauMeubleAD(){

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JTextField largeurInput = new JTextField("", 6);
        largeurInput.setPreferredSize(new Dimension(10, 25));

        JTextField longeurInput = new JTextField("", 6);
        longeurInput.setPreferredSize(new Dimension(10, 25));

        JPanel inputDiamPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JTextField diamInput = new JTextField("", 6);
        diamInput.setPreferredSize(new Dimension(10, 25));

        JPanel BoutonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        toiletteButton = creerBoutonsMobiles("Interface/assets/toilette_logo.png", "Toilette");
        bainButton = creerBoutonsMobiles("Interface/assets/bain_logo.png", "Bain");
        doucheButton =  creerBoutonsMobiles("Interface/assets/douche_logo.png", "Douche");
        vaniteButton = creerBoutonsMobiles("Interface/assets/vanite_logo.png", "Vanité");
        lavaboButton = creerBoutonsMobiles("Interface/assets/lavabo_logo.png", "Lavabo");

        BoutonPanel.add(toiletteButton);
        BoutonPanel.add(bainButton);
        BoutonPanel.add(doucheButton);
        BoutonPanel.add(vaniteButton);
        BoutonPanel.add(lavaboButton);

        root.add(inputPanel);
        inputPanel.setMaximumSize(inputPanel.getPreferredSize());

        root.add(inputDiamPanel);
        inputDiamPanel.setMaximumSize(inputDiamPanel.getPreferredSize());

        root.add(BoutonPanel);

        return root;
    }

    /**
     * @brief Permet de construire le contenu de l'onglet ElementMobile
     * @param title le titre de l'onglet dont on veut construire le contenu (avec ou sans drain)
     * @param defaults une LinkedHashMap contenant les différents éléments mobiles
     * @return un JComponentreprésentant le contenu des sous onglets d'ElementMobiles
     */
    private JComponent makeElementsSubTab(String title, Map<String,int[]> defaults)
    {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.add(Box.createVerticalStrut(8));

        // Formulaire simple avec JComboBox (nom pré-rempli)
        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        form.setAlignmentX(LEFT_ALIGNMENT);

        JComboBox<String> cbNom = new JComboBox<>(defaults.keySet().toArray(String[]::new));
        JTextField tfX = new JTextField("5\"", 4);
        JTextField tfY = new JTextField("2\"", 4);
        JTextField tfW = new JTextField("3\"", 4);
        JTextField tfL = new JTextField("3\"", 4);

        form.add(new JLabel("Nom :"));     form.add(cbNom);
        form.add(new JLabel("x :"));       form.add(tfX);
        form.add(new JLabel("y :"));       form.add(tfY);
        form.add(new JLabel("Largeur :")); form.add(tfW);
        form.add(new JLabel("Longueur :"));form.add(tfL);

        JTextField inputDiametre = null;

        if ("Avec drain".equals(title)){
            inputDiametre = new JTextField("2\"", 4);

            form.add(new JLabel("Diamètre drain : "));
            form.add(inputDiametre);
        }

        JTextField inputDiamFinal = inputDiametre;

        JButton bAdd = new JButton("Ajouter");
        bAdd.addActionListener(e -> {
            String nom = String.valueOf(cbNom.getSelectedItem());
            try {
                int x = imperial(tfX,false), y = imperial(tfY,false), w = imperial(tfW,false), l = imperial(tfL,false);

                if ("Avec drain".equals(title)) {

                    int diam = imperial(inputDiamFinal,false);
                    if (!controleur.ajouterMeubleDrain(nom, x, y, w, l, diam)) {
                        erreurLabel.clearErreur();
                        erreurLabel.afficherErreur("Placement impossible avec drain (hors salle ou zone tampon)");
                    } else {
                        historique.capturerEtat();
                        gridPanel.repaint();
                    }
                } else {
                    if (!controleur.ajouterMeuble(nom, x, y, w, l)) {
                        erreurLabel.clearErreur();
                        erreurLabel.afficherErreur("Placement impossible (hors salle ou zone tampon).");
                    } else {
                        historique.capturerEtat();
                        gridPanel.repaint();
                    }
                }
            }catch (NumberFormatException ex) {
                erreurLabel.clearErreur();
                erreurLabel.afficherErreur("Entrées non valides.");
            }
        });

        JPanel formWrap = new JPanel();
        formWrap.setLayout(new BoxLayout(formWrap, BoxLayout.Y_AXIS));
        formWrap.add(form);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.add(bAdd);
        formWrap.add(btnRow);


        root.add(formWrap);
        root.add(Box.createVerticalGlue());
        return root;
    }

    //Panneau “Opérations sur la sélection” (déplacer/supprimer/redimensionner)
    private JComponent buildSelectionOpsPanelMeuble()
    {
        JPanel p = new JPanel();
//        MeubleDTO meuble = gridPanel.getMeubleCourant();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(separator("Opérations sur la sélection (Meuble et Drain)"));

        JPanel move = new JPanel(new GridLayout(0,2,6,6));
        move.add(new JLabel("Nouveau x:")); move.add(tfMoveX);
        move.add(new JLabel("Nouveau y:")); move.add(tfMoveY);

        JButton bMove = new JButton("Déplacer meuble");
        bMove.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();

            if (meuble == null) { msg("Cliquez d'abord un meuble."); return; }
            try {
                boolean ok = controleur.deplacerMeuble(meuble.getIdDTO(), imperial(tfMoveX,false), imperial(tfMoveY,false));

                    if (!ok) {msg("Déplacement impossible (hors salle ou zone tampon).");
                    } else {
                        historique.capturerEtat();
                        gridPanel.repaint();
                    }
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        JButton bDel = new JButton("Supprimer");
        bDel.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();
            DrainDTO drain = gridPanel.getDrainCourant();

            if (meuble == null) { msg("Clique d'abord un meuble."); return; }

            boolean ok;
            if (drain != null) {
                ok = controleur.supprimerMeubleDrain(meuble.getIdDTO(), drain.getIdDTO());
            } else {
                msg("Aucun drain sélectionné. Si c'est un meuble sans drain, utilise la méthode supprimerMeuble(...) du contrôleur.");
                return;
            }

            if (ok) {
                historique.capturerEtat();
                gridPanel.clearSelection();
                gridPanel.repaint();
            }
        });

        JPanel resize = new JPanel(new GridLayout(0,2,6,6));
        resize.add(new JLabel("Nouv. largeur:"));  resize.add(tfResizeW);
        resize.add(new JLabel("Nouv. longueur:")); resize.add(tfResizeL);
        JButton bResize = new JButton("Redimensionner");
        bResize.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();

            if (meuble== null) { msg("Clique d'abord un meuble."); return; }
            try {
                boolean ok = controleur.redimensionnerMeuble(meuble.getIdDTO(), imperial(tfResizeW,false), imperial(tfResizeL,false));
                if (!ok)
                { msg("Taille impossible (hors salle ou zone tampon).");
                }
                else{
                    historique.capturerEtat();
                    gridPanel.repaint();}
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        //Déplacer drain avec panneau d'édition
        JPanel deplacerDrain = new JPanel(new GridLayout(0,2,6,6));
        deplacerDrain.add(new JLabel("Nouveau x:"));  deplacerDrain.add(tfnewPositionDrainX);
        deplacerDrain.add(new JLabel("Nouveau y:")); deplacerDrain.add(tfnewPositionDrainY);
        JButton bDeplacerDrain = new JButton("Déplacer Drain");
        bDeplacerDrain.addActionListener(e -> {
            DrainDTO drain = gridPanel.getDrainCourant();
            if (drain == null) { msg("Cliquez d'abord sur un drain."); return; }
            try {
                boolean ok = controleur.deplacerDrain(
                        drain.getIdDTO(),
                        imperial(tfnewPositionDrainX,false),
                        imperial(tfnewPositionDrainY,false)
                );

                if (!ok) {
                    msg("Déplacement du drain impossible (hors meuble ou zone tampon).");
                } else {
                    historique.capturerEtat();
                    gridPanel.repaint();
                }

            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        //Déplacer le drain dans le mur

        String[] directionDrainMur = {"Gauche", "Droite", "Haut", "Bas"};
        JComboBox<String> directionDrainDropDown = new JComboBox<>(directionDrainMur);

        JButton bDrainMur = new JButton("Drain dans mur");
        bDrainMur.addActionListener(e -> {

            DrainDTO drainSelectionne = gridPanel.getDrainCourant();
            if (drainSelectionne == null) {
                msg("Cliquez d'abord sur un drain.");
                return;
            }

            String directionString = directionDrainDropDown.getSelectedItem().toString();

            System.out.println(directionString);

            boolean ok = controleur.drainMur(drainSelectionne.getIdDTO(),directionString);

            if (!ok) {System.out.println("Le drain ne peut pas être déplacé dans le mur");
            } else {
                historique.capturerEtat();
                controleur.regenMembrane();
                gridPanel.repaint();
            }
        });


        //Rédimensionner drain meuble avec panneau d'édition
        JPanel redimensionnerDrain = new JPanel(new GridLayout(0,2,6,6));
        redimensionnerDrain.add(new JLabel("Nouv. diamètre:"));  redimensionnerDrain.add(tfnewDiametreDrain);
        JButton bRedimensionnerDrain = new JButton("Redimensionner");
        bRedimensionnerDrain.addActionListener(e -> {
            DrainDTO drain = gridPanel.getDrainCourant();
            if (drain == null) { msg("Cliquez d'abord sur le drain."); return; }
            try {
                boolean ok = controleur.redimensionnerDrain(drain.getIdDTO(), imperial(tfnewDiametreDrain,false));

                if (!ok) {
                    msg("Rédimensionnement du drain impossible (hors meuble ou zone tampon).");
                } else {
                    historique.capturerEtat();
                    gridPanel.repaint();
                }

            } catch (NumberFormatException ex) { msg("Entrées non valides."); }


        });

        //Deplacer element chauffant vers mur Gauche
        JButton bMoveEltChauffant = new JButton("Déplacer meuble sur le mur gauche");
        bMoveEltChauffant.addActionListener(e -> {
            MeubleDTO meuble  = gridPanel.getMeubleCourant();
            if (meuble == null) { msg("Cliquez d'abord sur l'élément chauffant"); return; }
            try {
                boolean ok = controleur.deplacerMeuble(meuble.getIdDTO(), 0, meuble.getPositionMeubleDTO_Y());

                if (!ok) {msg("Déplacement impossible (hors salle ou zone tampon).");
                } else {
                    historique.capturerEtat();
                    gridPanel.repaint();
                }
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }

        });

        //Deplacer element chauffant vers mur Droit
        JButton bMoveEltChauffantD = new JButton("Déplacer meuble sur le mur droit");
        bMoveEltChauffantD.addActionListener(e -> {
            MeubleDTO meuble  = gridPanel.getMeubleCourant();
            if (meuble == null) { msg("Cliquez d'abord sur l'élément chauffant"); return; }
            try {
                boolean ok = controleur.deplacerMeuble(meuble.getIdDTO(), controleur.getSalleDeBain().getWitdh()-meuble.getWidthDTO(),meuble.getPositionMeubleDTO_Y());

                if (!ok) {msg("Déplacement impossible (hors salle ou zone tampon).");
                } else {
                    historique.capturerEtat();
                    gridPanel.repaint();
                }
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }

        });

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row1.add(move);   row1.add(bMove);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row2.add(resize); row2.add(bResize);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row3.add(deplacerDrain); row3.add(bDeplacerDrain);
        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row4.add(redimensionnerDrain); row4.add(bRedimensionnerDrain);
        JPanel row5 = new JPanel(new FlowLayout(FlowLayout.RIGHT)); row5.add(bDel);
        JPanel row6 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row6.add(bDrainMur); row6.add(directionDrainDropDown);
        JPanel row7 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row7.add(bMoveEltChauffant);
        JPanel row8 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row8.add(bMoveEltChauffantD);

        p.add(row1); p.add(row2); p.add(row3); p.add(row4); p.add(row5);p.add(row6); p.add(row7); p.add(row8);
        return p;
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

    public static void brancherActionsMenu(JMenuBar menuBar,Component parent, Controleur controleur,Runnable refreshUI, GridPanel gridPanel,Historique historique) {
        JMenu fileMenu = menuBar.getMenu(0);
        JMenuItem saveMenuItem = fileMenu.getItem(0);
        JMenuItem chargerMenuItem = fileMenu.getItem(1);
        JMenuItem pngMenuItem = fileMenu.getItem(2);

        JMenu editMenu = menuBar.getMenu(1);
        JMenuItem undoButton = editMenu.getItem(0);
        JMenuItem redoButon = editMenu.getItem(1);

        saveMenuItem.addActionListener(e -> {
            Memoire.ActionsFichier.actionSauvegarder(parent, controleur,refreshUI);
        });

        chargerMenuItem.addActionListener(e -> {
            Memoire.ActionsFichier.actionCharger(parent,controleur,refreshUI);
        });

        pngMenuItem.addActionListener(e ->
                Memoire.Export.exporterPNG(parent, gridPanel)
        );

        undoButton.addActionListener(e -> {
            if(historique != null && historique.undo()){
                if(gridPanel != null) gridPanel.clearSelection();
                if(refreshUI != null) refreshUI.run();
                if(gridPanel != null) gridPanel.repaint();
            }
        });

        redoButon.addActionListener(e -> {
            if(historique != null && historique.redo()){
                if(gridPanel != null) gridPanel.clearSelection();
                if(refreshUI != null) refreshUI.run();
                if(gridPanel != null) gridPanel.repaint();
            }
        });


    }

    // Panneau “Redimensionner la pièce” en impérial (2 lignes : largeur, longueur)
    private JComponent buildResizeRoomPanelImperial() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.add(separator("Redimensionner la pièce (impérial)"));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Largeur :"));
        form.add(tfRoomLargeur);
        form.add(new JLabel("Longueur :"));
        form.add(tfRoomLongueur);

        JButton bApply = new JButton("Appliquer");
        bApply.addActionListener(e -> {
            try {
                int largeurPouces = imperial(tfRoomLargeur, true);
                int longueurPouces = imperial(tfRoomLongueur, true);
                boolean ok = controleur.redimensionnerSalleDeBain(largeurPouces, longueurPouces);
                if (!ok) {
                    erreurLabel.clearErreur();
                    erreurLabel.afficherErreur("Redimension impossible : un meuble dépasserait la nouvelle zone.");
                } else {
                    historique.capturerEtat();
                    erreurLabel.clearErreur();
                    gridPanel.repaint();
                }
            } catch (NumberFormatException ex) {
                erreurLabel.clearErreur();
                erreurLabel.afficherErreur("Entrées non valides pour les dimensions de la pièce.");
            }
        });



        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.add(bApply);

        root.add(form);
        root.add(btnRow);
        root.add(Box.createVerticalStrut(10));
        root.add(separator("Redimensionnement proportionnel"));

        JPanel scaleInputs = new JPanel(new FlowLayout(FlowLayout.LEFT));

        tfScaleX.setColumns(3);
        tfScaleY.setColumns(3);

        scaleInputs.add(new JLabel("Facteur X :"));
        scaleInputs.add(tfScaleX);
        scaleInputs.add(new JLabel("Facteur Y :"));
        scaleInputs.add(tfScaleY);

        root.add(scaleInputs);

        JButton bScale = new JButton("Appliquer Scale");
        bScale.setAlignmentX(Component.CENTER_ALIGNMENT);

        bScale.addActionListener(e -> {
            try {
                double scaleX = Double.parseDouble(tfScaleX.getText().trim());
                double scaleY = Double.parseDouble(tfScaleY.getText().trim());

                if (scaleX <= 0 || scaleY <= 0) {
                    erreurLabel.clearErreur();
                    erreurLabel.afficherErreur("Les facteurs doivent être positifs.");
                    return;
                }

                boolean ok = controleur.scalePiece(scaleX, scaleY);
                if (!ok) {
                    erreurLabel.clearErreur();
                    erreurLabel.afficherErreur("Scaling impossible.");
                } else {
                    historique.capturerEtat();
                    erreurLabel.clearErreur();
                    gridPanel.repaint();
                }
            } catch (NumberFormatException ex) {
                erreurLabel.clearErreur();
                erreurLabel.afficherErreur("Facteurs non valides (ex: 2.0, 1.5).");
            }
        });

        root.add(bScale);

        return root;
    }
    //Entièretée des accesseurs pour chacun des boutons
    public JButton getToiletteButton() {
        return toiletteButton;
    };
    public JButton getLavaboButton() {
        return lavaboButton;
    }
    public JButton getDoucheButton() {
        return doucheButton;
    }
    public JButton getBainButton() {
        return bainButton;
    }
    public JButton getVaniteButton() {
        return vaniteButton;
    }
    public JButton getArmoireButton() {
        return armoireButton;
    }
    public JButton getCalorifereButton() {
        return calorifereButton;
    }
    public JButton getSecheServiteButton() {
        return secheServietteButton;
    }
    public JButton getConvecteurButton() {
        return convecteurButton;
    }
    public JButton getComptoirButton() {
        return comptoirButton;
    }


    // ---------- utilitaires UI ----------
    private static JPanel placeholder(String text) {
        JPanel p = new JPanel(new BorderLayout());
        JTextArea ta = new JTextArea(text);
        ta.setEditable(false);
        ta.setOpaque(false);
        p.add(ta, BorderLayout.CENTER);
        return p;
    }

    private static JComponent separator(String title) {
        JPanel wrap = new JPanel(new BorderLayout());
        JLabel l = new JLabel(title);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(new JSeparator(), BorderLayout.SOUTH);
        return wrap;
    }

    /**fais en s'aidant de chat gpt*/
    private static int imperial(JTextField tf, boolean piece) {
        String input = tf.getText().trim();

        if (input.isEmpty()) {
            throw new NumberFormatException("Champ vide");
        }

        input = input.replaceAll("\\s+", " ");

        int feet = 0;
        int inch = 0;
        boolean demiPouce = false;

        // x' y" 1/2
        if (input.matches("\\d+'\\s*\\d+\"\\s*1\\/2")) {
            String[] parts = input.split("'");

            feet = Integer.parseInt(parts[0].trim());

            String reste = parts[1].trim();   // ex: 5" 1/2
            String[] sous = reste.split("\"");

            inch = Integer.parseInt(sous[0].trim());
            demiPouce = true;
        }
        // x' 1/2
        else if (input.matches("\\d+'\\s*1\\/2")) {
            String[] parts = input.split("'");
            feet = Integer.parseInt(parts[0].trim());
            demiPouce = true;
        }
        // x'y"
        else if (input.matches("\\d+'\\s*\\d+\"")) {
            String[] parts = input.split("'");
            feet = Integer.parseInt(parts[0].trim());
            inch = Integer.parseInt(parts[1].replace("\"","").trim());
        }
        // x' (pieds seuls avec apostrophe)
        else if (input.matches("\\d+'")) {
            feet = Integer.parseInt(input.replace("'", "").trim());
        }
        // y" 1/2
        else if (input.matches("\\d+\"\\s*1\\/2")) {
            String[] parts = input.split("\"");
            inch = Integer.parseInt(parts[0].trim());
            demiPouce = true;
        }
        // y"
        else if (input.matches("\\d+\"")) {
            inch = Integer.parseInt(input.replace("\"",""));
        }
        // 1/2 seul
        else if (input.equals("1/2")) {
            demiPouce = true;
        }
        // nombre seul
        else if (input.matches("\\d+")) {
            if (piece) {
                feet = Integer.parseInt(input);
            } else {
                inch = Integer.parseInt(input);
            }
        }
        else {
            throw new NumberFormatException(
                    "Format invalide. Exemples acceptés : 2' 5\" 1/2 , 2'1/2 , 5\" 1/2"
            );
        }

        if (feet < 0 || inch < 0) {
            throw new NumberFormatException("Valeurs négatives interdites.");
        }

        // Conversion :
        // 1 pied = 24 cases
        // 1 pouce = 2 cases
        // 1/2 pouce = 1 case
        return (feet * 24) + (inch * 2) + (demiPouce ? 1 : 0);
    }



    private void msg(String s) {
        erreurLabel.clearErreur();
        erreurLabel.afficherErreur(s); }


}


