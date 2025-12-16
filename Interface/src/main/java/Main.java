import Controleur.Controleur;

import Domaine.Algorithme;
import Domaine.Nodes;
import DomaineDTO.NodesDTO;
import Inputs.ErreurLabel;
import Inputs.SourisLabel;
import Inputs.Zoom;
import gui.GridPanel;
import gui.FenetreDepart;
import Memoire.AutoSauvegarde;
import Memoire.Historique;
import gui.gui_panneauEdition;

import static gui.gui_panneauEdition.createMenuBar;

import javax.swing.JFrame;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import com.formdev.flatlaf.FlatDarkLaf;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            FlatDarkLaf.setup();
            Controleur controleur = new Controleur();

            //Fenêtres de départ + initialisation de la salle de bain
            boolean chargeAuto = AutoSauvegarde.existe()
                    && AutoSauvegarde.charger(controleur);

            if (!chargeAuto) {

                int choix = FenetreDepart.optionsPieceFenetre();
                if (choix == JOptionPane.CLOSED_OPTION) return;

                if (choix == 1) {
                    FenetreDepart start = new FenetreDepart();
                    start.nouvellePieceFenetre();
                    int longueurInit = start.getLongueurPiece();
                    int largeurInit = start.getLargeurPiece();
                    controleur.createSalleDeBain(largeurInit, longueurInit);

                } else if (choix == 0) {
                    boolean ok = FenetreDepart.chargerPieceExistante(controleur);
                    if (!ok) return;

                } else {
                    return;
                }
            }

            Historique historique = new Historique(controleur, -1);
            historique.reset();

            //Afficher JLabel qui gère les erreurs
            ErreurLabel erreurLabel = new ErreurLabel();
            erreurLabel.setHorizontalAlignment(JLabel.LEFT);

            GridPanel gridPanel = new GridPanel(controleur, erreurLabel);

            //Fenêtre principale
            JFrame frame = new JFrame("Heat My Floor");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    AutoSauvegarde.sauvegarder(controleur);
                }
            });
            frame.setLayout(new BorderLayout());
            frame.add(gridPanel, BorderLayout.CENTER);

            //drag & drop
            JLayeredPane layeredPane = frame.getLayeredPane();

            Zoom zoomHandler = new Zoom(gridPanel);
            gridPanel.setZoom(zoomHandler);

            //Afficher le JLabel qui montre les coordonnées de la souris
            JLabel sourisLabel = new JLabel();
            sourisLabel.setHorizontalAlignment(JLabel.LEFT);

            JPanel sourisPanel = new JPanel();
            sourisPanel.setLayout(new BorderLayout());
            sourisPanel.setBackground(new Color(30, 55, 90));
            sourisPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 40)));
            sourisPanel.setOpaque(true);
            sourisPanel.setPreferredSize(new Dimension(0, 30));
            sourisPanel.add(sourisLabel, BorderLayout.CENTER);

            SourisLabel SLabel = new SourisLabel(sourisLabel, controleur, gridPanel, zoomHandler);
            gridPanel.addMouseMotionListener(SLabel);


            //Afficher JLabel qui gère les erreurs
            JPanel erreurPanel = new JPanel();
            erreurPanel.setLayout(new BorderLayout());
            erreurPanel.setBackground(new Color(30, 55, 90));
            erreurPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 40)));
            erreurPanel.setOpaque(true);
            erreurPanel.setPreferredSize(new Dimension(0, 30));
            erreurPanel.add(erreurLabel, BorderLayout.CENTER);

            JPanel controlPanel = new JPanel(new BorderLayout());
            controlPanel.add(erreurPanel, BorderLayout.NORTH);
            controlPanel.add(sourisPanel, BorderLayout.SOUTH);
            controlPanel.add(gridPanel, BorderLayout.CENTER);

            frame.add(controlPanel);



            //Hover
            gui.MeubleHoverHandler hover = new gui.MeubleHoverHandler(controleur, new Zoom(gridPanel), gridPanel);
            Inputs.selectionManager selectHover = new Inputs.selectionManager(controleur, zoomHandler, gridPanel);
            gridPanel.addMouseMotionListener(hover);
            gridPanel.addMouseListener(selectHover);

            //Selection
            Inputs.selectionManager select = new Inputs.selectionManager(controleur, zoomHandler, gridPanel);
            gridPanel.addMouseListener(select);


            //Deplacer meuble
            gui.MeubleMoveDragHandler moveHandler = new gui.MeubleMoveDragHandler(
                    gridPanel, controleur, zoomHandler, layeredPane, hover,historique
            );
            gridPanel.addMouseListener(moveHandler);
            gridPanel.addMouseMotionListener(moveHandler);
            gridPanel.addMouseListener(zoomHandler);
            gridPanel.addMouseMotionListener(zoomHandler);


            gui.FormeIrreguliereHandler formeHandler = new gui.FormeIrreguliereHandler(
                    gridPanel, controleur, zoomHandler
            );
            gridPanel.setFormeHandler(formeHandler);
            gridPanel.addMouseListener(formeHandler);
            gridPanel.addMouseMotionListener(formeHandler);
            gridPanel.addKeyListener(formeHandler);




            // Creation et affichage du panneau d'edition des meubles sur la droite
            gui_panneauEdition guiPanneauEdition = new gui_panneauEdition(controleur, gridPanel, layeredPane, erreurLabel, formeHandler,historique);
            frame.add(guiPanneauEdition, BorderLayout.WEST);

            gui.dragController controllerDrag = new gui.dragController(guiPanneauEdition, controleur, gridPanel,
                    layeredPane,zoomHandler,historique);





            //Menu


            /*JMenuBar menuBar = createMenuBar();
            frame.setJMenuBar(menuBar);

            gui_panneauEdition.brancherActionsMenu(
                    menuBar,
                    frame,
                    controleur,
                    () -> { gridPanel.revalidate(); gridPanel.repaint(); },
                    gridPanel,
                    historique
            );*/

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
        });
    }
}

