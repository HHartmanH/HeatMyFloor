import Controleur.Controleur;
import DomaineDTO.SalleDeBainDTO;
import Inputs.Zoom;
import gui.GridPanel;
import gui.gui_HeatMyFloor;
import static gui.gui_HeatMyFloor.createMenuBar;
import Domaine.SalleDeBain;
import Domaine.Point;
import gui.gui_panneauEdition;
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
            Point Position_douche = new Point(0,0);

            //Point Position_bain = new Point(23,5);
            Controleur controleur = new Controleur();
            SalleDeBainDTO salle = controleur.getSalleDeBain();

            //Test création de la salle de bain + ajouter meuble avec le controleur
            controleur.createSalleDeBain(50,50);
            //controleur.ajouterThermostat(0, 0);
            //   controleur.ajouterMeuble("DOUCHE",Position_douche.getPositionX(), Position_douche.getPositionY(), 6,8);
            GridPanel gridPanel = new GridPanel(controleur);
            gui_HeatMyFloor mainWindow = new gui_HeatMyFloor();
            mainWindow.connecterSalle(salle, gridPanel);
            gridPanel.setPreferredSize(new Dimension(850, 0));
            JFrame frame = new JFrame("Heat My Floor");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.add(gridPanel, BorderLayout.EAST);

            //Menu
            JMenuBar menuBar = createMenuBar();
            frame.setJMenuBar(menuBar);
            frame.add(mainWindow.getHeatMyFloor(), BorderLayout.CENTER);

            //Hover
            gui.MeubleHoverHandler hover = new gui.MeubleHoverHandler(controleur, new Zoom(gridPanel), gridPanel);
            Inputs.selectionManager select = new Inputs.selectionManager(salle, controleur, new Zoom(gridPanel), gridPanel);
            gridPanel.addMouseMotionListener(hover);
            gridPanel.addMouseListener(select);

            //drag & drop
            JLayeredPane layeredPane = frame.getLayeredPane();
            gui.dragController controller = new gui.dragController(mainWindow,controleur,gridPanel,
                    layeredPane, new Zoom(gridPanel));

            // Creation et affichage du panneau d'edition des meubles sur la droite
            gui_panneauEdition guiPanneauEdition = new gui_panneauEdition(controleur, gridPanel, layeredPane);
            frame.add(guiPanneauEdition,BorderLayout.WEST);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
        });
    }
}

