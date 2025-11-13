/**
 * @file dragController.java
 * @brief Contrôleur de glisser-déposer (Drag & Drop) pour placer des meubles depuis l’UI sur la grille.
 * Ce contrôleur :
 * - gère la prise en main d’un bouton (représentant un type de @ref Meublier) ;
 * - affiche le bouton en surcouche dans un @ref JLayeredPane pendant le déplacement ;
 * - calcule la cellule de destination dans @ref GridPanel à la relâche ;
 * - (point d’extension) permettrait d’appeler @ref SalleDeBain#placerMeuble pour valider l’emplacement.
 */
package gui;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.util.HashMap;

import Controleur.Controleur;
import Domaine.Meublier;
import Domaine.SalleDeBain;
import Domaine.ElementMobile;

import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;
import Inputs.Zoom;

import javax.swing.*;

/**
 * @class dragController
 * @brief Contrôleur MouseListener/MouseMotion pour le Drag & Drop des boutons-meubles.
 * Utilisation typique :
 * - Attacher ce contrôleur aux boutons d’outils (ex.: toilette).
 * - Lors d’un @c mousePressed, le bouton cliqué est déplacé dans la couche @c DRAG_LAYER.
 * - Lors d’un @c mouseDragged, la position du bouton suit la souris.
 * - Lors d’un @c mouseReleased, la position finale est convertie en coordonnées de grille.
 * Remarque : l’ajout effectif dans la @ref SalleDeBain est laissé en point d’extension
 * (voir le code commenté indiquant un appel possible à @c placerMeuble).
 */
public class dragController extends MouseMotionAdapter implements MouseListener{

    /** @brief Référence à l’interface principale (générée par l’UI Designer). */
    private final gui_HeatMyFloor gui;
    /** @brief Modèle de la salle (grille logique et meubles). */
    private final SalleDeBainDTO salle;
    /** @brief Panneau de grille (rendu visuel et utilitaires comme @c getCellsize). */
    private final GridPanel gridPanel;
    /** @brief Association bouton → type de meuble à instancier. */
    public HashMap<JButton, Meublier> boutonEnum;
    /** @brief Panneau superposé permettant d’afficher le bouton en mode “drag”. */
    private final JLayeredPane layeredPane;
    /** @brief Zoom du gridPanel */
    private final Zoom zoom;
    private Controleur salleCtrl;
    private ElementMobile meubleSelectionne = null;

    /** @brief Bouton actuellement en déplacement (null si aucun). */
    JButton boutonActuel = null;
    /** @brief Type de meuble correspondant au bouton en déplacement. */
    Meublier meubleActuel = null;

    /** @brief Décalage interne clic/bouton pour un drag fluide. */
    Point offset;
    /** @brief Sauvegarde X d’origine du bouton (avant drag). */
    int initX = 0;
    /** @brief Sauvegarde Y d’origine du bouton (avant drag). */
    int initY = 0;
    /** @brief Position X du pointeur au moment du press. */
    int sourisX = 0;
    /** @brief Position Y du pointeur au moment du press. */
    int sourisY = 0;

    /**
     * @brief Constructeur du contrôleur de Drag & Drop.
     * @param gui          Référence à l’UI principale.
     * @param controleur        Modèle de salle pour placer/valider les meubles.
     * @param gridPanel    Grille de rendu où déposer les meubles.
     * @param layeredPane  Couche Swing utilisée pour afficher l’élément en survol.
     */
    public dragController(gui_HeatMyFloor gui, Controleur controleur, GridPanel gridPanel,
                          JLayeredPane layeredPane, Zoom zoom) {
        this.salleCtrl = controleur;
        this.salle = salleCtrl.getSalleDeBain();
        this.gridPanel = gridPanel;
        this.gui = gui;
        this.zoom = zoom;
        this.boutonEnum = new HashMap<>();
        this.layeredPane = layeredPane;
        boutonEnum.put(gui.getToiletteButton(), Meublier.TOLETTE);
        boutonEnum.put(gui.getLavaboButton(), Meublier.LAVABO);
        boutonEnum.put(gui.getSecheServiteButton(), Meublier.SECHESERVIETTE);
        boutonEnum.put(gui.getArmoireButton(), Meublier.ARMOIRE);
        boutonEnum.put(gui.getCalorifereButton(), Meublier.CALORIFERE);
        boutonEnum.put(gui.getPlintheButton(), Meublier.PLINTHE);
        boutonEnum.put(gui.getConvecteurButton(), Meublier.CONVECTEUR);
        boutonEnum.put(gui.getDoucheButton(), Meublier.DOUCHE);
        boutonEnum.put(gui.getVaniteButton(), Meublier.VANITE);
        boutonEnum.put(gui.getComptoirButton(), Meublier.COMPTOIR);
        boutonEnum.put(gui.getBainButton(), Meublier.BAIN);

        for (var bouton : boutonEnum.keySet()) {
            bouton.addMouseListener(this);
            bouton.addMouseMotionListener(this);
        }

    }

    /**
     * @brief Début du drag : on “prend” le bouton et on le met dans la couche de drag.
     * @param e Événement souris.
     */
    @Override
    public void mousePressed(MouseEvent e) {

        //Boucle pour choisir les caractérisqtiques du meubles selon le bouton choisi
        for (JButton clicButton : boutonEnum.keySet()) {
            //On prend le la source du components où la souris à cliqué
            if (clicButton == e.getSource()) {
            meubleActuel = boutonEnum.get(clicButton);

                //création d'un bouton clone
                boutonActuel = new JButton(clicButton.getText());
                boutonActuel.setSize(clicButton.getSize());

                //position initiale du clone
                Point p = SwingUtilities.convertPoint(clicButton.getParent(), clicButton.getLocation(), layeredPane);
                boutonActuel.setLocation(p.x - clicButton.getWidth()/2, p.y - clicButton.getHeight()/2);
                offset = new Point(clicButton.getWidth()/2, clicButton.getHeight()/2);

                layeredPane.add(boutonActuel, JLayeredPane.DRAG_LAYER);
                layeredPane.repaint();
                return;
            }

        }
        //Si aucun bouton d'appuyer, on renvoie rien
        if  (boutonActuel == null) {
            return;
        }

        //On sauvegarde les coordonnées
        Point p = SwingUtilities.convertPoint(boutonActuel.getParent(), boutonActuel.getLocation(), layeredPane);
        initX = p.x;
        initY = p.y;
        sourisX = e.getX();
        sourisY = e.getY();
        offset = e.getPoint();

    }

    /**
     * @brief Fin du drag : calcul de la cellule et dépôt sur la grille (point d’extension pour valider côté modèle).
     * @param e Événement souris.
     */
    @Override
    public void mouseDragged(MouseEvent e) {
        if (boutonActuel == null) return;

        Component source = (Component) e.getSource();
        Point p = SwingUtilities.convertPoint(source,e.getPoint(), layeredPane);

        boutonActuel.setLocation(p.x - offset.x, p.y - offset.y);
        layeredPane.repaint();
    }

    /**
     * @biref Lorsque le bouton est relâché, le component est laché sur la grille de GridPanel.
     * @param e l'événement à mettre en marche
     */
    @Override
    public void mouseReleased(MouseEvent e) {

        if (boutonActuel == null || meubleActuel == null) {
            return;
        }
        //supprimer bouton clone
        layeredPane.remove(boutonActuel);

        //convertir la position
        Component source = (Component) e.getSource();
        Point dropPoint = SwingUtilities.convertPoint(source, e.getPoint(), gridPanel);

        //calcul des coordonnées de grille (avec traduction du zoom)
        double worldX = (dropPoint.x - zoom.getTranslateX())/ zoom.getZoom();
        double worldY = (dropPoint.y - zoom.getTranslateY())/ zoom.getZoom();

        int pixelToCoordX = (int)(worldX / gridPanel.getCellsize());
        int cellYFromTop = (int)(worldY / gridPanel.getCellsize());
        int pixelToCoordY = salle.getLength() - 1 - cellYFromTop;


        //créer et placer le meuble avec sa position
        Domaine.Point position = new Domaine.Point(pixelToCoordX, pixelToCoordY);
        //MeubleDTO meuble = new MeubleDTO(position, meubleActuel, 6, 8 );


        boolean disponible = salleCtrl.ajouterMeuble(meubleActuel.name(), position.getPositionX(), position.getPositionY(), 6,8);

        if (!disponible) {
            JOptionPane.showMessageDialog(null, "Impossible de placer le meuble");}

        //redessiner
        gridPanel.repaint();
        layeredPane.repaint();

        boutonActuel = null;
        meubleActuel = null;
    }


    /** @brief Clic simple (non utilisé ici). */
    @Override
    public void mouseClicked(MouseEvent e) {}

    /** @brief Entrée de souris (non utilisé ici). */
    @Override
    public void mouseEntered(MouseEvent e) {
    }

    /** @brief Sortie de souris (non utilisé ici). */
    @Override
    public void mouseExited(MouseEvent e) {}
}
