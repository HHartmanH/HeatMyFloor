package gui;


import Controleur.Controleur;
import DomaineDTO.MeubleDTO;
import Inputs.ErreurLabel;
import Inputs.Zoom;
import Memoire.Historique;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MeubleMoveDragHandler extends MouseAdapter {

    private final GridPanel gridPanel;
    private final Controleur controleur;
    private final Zoom zoom;
    private final JLayeredPane layeredPane;
    private final MeubleHoverHandler hoverHandler;
    private final Historique historique;

    private MeubleDTO meubleEnDeplacemement = null;
    private Point offsetSourisDansCell;
    private Point positionOriginale;
    private JPanel fantomeMeuble = null;
    private ErreurLabel erreurLabel;

    private static final int SEUIL_DRAG = 5;
    private Point positionInitialeSouris;
    private boolean estEnDrag = false;

    /**
     * @brief Constructeur du gestionnaire de déplacement de meubles.
     * @param gridPanel Le panneau de grille où sont affichés les meubles
     * @param controleur Le contrôleur pour accéder aux données et effectuer les modifications
     * @param zoom Le gestionnaire de zoom pour les conversions de coordonnées
     * @param layeredPane Le conteneur pour afficher le fantôme de déplacement
     * @param hoverHandler Le gestionnaire de survol pour coordination
     */

    public MeubleMoveDragHandler(GridPanel gridPanel, Controleur controleur, Zoom zoom, JLayeredPane layeredPane, MeubleHoverHandler hoverHandler, Historique historique) {
        this.gridPanel = gridPanel;
        this.controleur = controleur;
        this.zoom = zoom;
        this.layeredPane = layeredPane;
        this.hoverHandler = hoverHandler;
        this.historique = historique;
    }

    public void mousePressed(MouseEvent e) {
        if (e.getButton() != MouseEvent.BUTTON1) {
            return;
        }

        positionInitialeSouris = e.getPoint();
        estEnDrag = false;

        double worldX = (e.getX() - zoom.getTranslateX()) / zoom.getZoom();
        double worldY = (e.getY() - zoom.getTranslateY()) / zoom.getZoom();
        int cellSize = gridPanel.getCellsize();

        int cellX = (int)(worldX/cellSize);
        int cellYFromTop = (int)(worldY/cellSize);
        int cellY = controleur.getSalleDeBain().getLength() - 1- cellYFromTop;

        MeubleDTO meubleTrouve = null;

        for (MeubleDTO m : controleur.getListeMeubleDTO()) {
            if (cellX >= m.getPositionMeubleDTO_X() &&
                    cellX < m.getPositionMeubleDTO_X() + m.getWidthDTO() &&
                    cellY >= m.getPositionMeubleDTO_Y() &&
                    cellY < m.getPositionMeubleDTO_Y() + m.getLengthDTO()) {
                meubleTrouve = m;
                break;

            }
        }

        if (meubleTrouve == null) {
            return;
        }
        zoom.setPanEnabled(false);

        meubleEnDeplacemement = meubleTrouve;

        positionOriginale = new Point(
                meubleEnDeplacemement.getPositionMeubleDTO_X(),
                meubleEnDeplacemement.getPositionMeubleDTO_Y()
        );

        int meublePixelX = meubleEnDeplacemement.getPositionMeubleDTO_X() * cellSize;
        int meublePixelYtop = (controleur.getSalleDeBain().getLength() - (meubleEnDeplacemement.getPositionMeubleDTO_Y() + meubleEnDeplacemement.getLengthDTO()))* cellSize;

        offsetSourisDansCell = new Point(
                (int) (worldX - meublePixelX),
                (int) (worldY - meublePixelYtop)
        );
    }

    public void mouseDragged(MouseEvent e) {
        if (meubleEnDeplacemement == null) {
            return;
        }

        if (!estEnDrag) {
            int dx = e.getX() - positionInitialeSouris.x;
            int dy = e.getY() - positionInitialeSouris.y;
            double distance = Math.sqrt (dx * dx + dy * dy);

            if (distance > SEUIL_DRAG) {
                estEnDrag = true;
                zoom.setPanEnabled(false);
                creerFantomeMeuble();
                hoverHandler.resetHover();
            }else {
                return;
            }
        }
        if (fantomeMeuble != null) {
            Point positionLayered = SwingUtilities.convertPoint(gridPanel, e.getPoint(), layeredPane);
            fantomeMeuble.setLocation(
                    positionLayered.x - (int)(offsetSourisDansCell.x * zoom.getZoom()),
                    positionLayered.y - (int)(offsetSourisDansCell.y * zoom.getZoom())
            );
            layeredPane.repaint();
        }
    }

    public void mouseReleased(MouseEvent e) {

        zoom.setPanEnabled(true);

        if (meubleEnDeplacemement == null) {
            return;
        }

        zoom.setPanEnabled(true);

        if (fantomeMeuble != null) {
            layeredPane.remove(fantomeMeuble);
            layeredPane.repaint();
            fantomeMeuble = null;
        }

        if (!estEnDrag) {
            meubleEnDeplacemement = null;
            return;
        }

        double worldX = (e.getX() - zoom.getTranslateX()) / zoom.getZoom();
        double worldY = (e.getY() - zoom.getTranslateY()) / zoom.getZoom();

        int cellSize = gridPanel.getCellsize();

        int nouvelleCellX = (int)(worldX - offsetSourisDansCell.x) / cellSize;
        int cellYFromTop = (int)(worldY - offsetSourisDansCell.y) / cellSize;
        int nouvelleCellY = controleur.getSalleDeBain().getLength() - 1 - cellYFromTop - (meubleEnDeplacemement.getLengthDTO()- 1);

        //verif limites

        int roomWidth = controleur.getSalleDeBain().getWitdh();
        int roomLength = controleur.getSalleDeBain().getLength();

        boolean horsLimites = false;

        if (nouvelleCellX<0 || nouvelleCellY <0){
            horsLimites = true;
        }

        else if (nouvelleCellX + meubleEnDeplacemement.getWidthDTO()> roomWidth){
            horsLimites = true;
        }

        else if (nouvelleCellY + meubleEnDeplacemement.getLengthDTO()>roomLength){
            horsLimites = true;
        }

        if (horsLimites) {
            meubleEnDeplacemement = null;
            estEnDrag = false;
            gridPanel.repaint();
            return;
        }

        if (nouvelleCellX == positionOriginale.x && nouvelleCellY == positionOriginale.y) {
            meubleEnDeplacemement = null;
            estEnDrag = false;
            gridPanel.repaint();
            return;
        }

        boolean success = controleur.deplacerMeuble(
                meubleEnDeplacemement.getIdDTO(),
                nouvelleCellX,
                nouvelleCellY
        );

        if (!success) {
            erreurLabel.clearErreur();
            erreurLabel.afficherErreur("Erreur : Impossible de placer le meuble");
        } else {
            boolean filsTraverseMeuble = controleur.verifierFilTraverseMeuble(
                    nouvelleCellX,
                    nouvelleCellY,
                    meubleEnDeplacemement.getWidthDTO(),
                    meubleEnDeplacemement.getLengthDTO()

            );

            if (filsTraverseMeuble) {

                System.out.println("Le fil traverse un meuble");
                controleur.recalculerCheminFil();
            } else {
                System.out.print("Le fil ne traverse pas de meuble");
            }
            historique.capturerEtat();
        }
        meubleEnDeplacemement = null;
        estEnDrag = false;
        gridPanel.repaint();
    }

    private void creerFantomeMeuble() {
        int cellSize = gridPanel.getCellsize();
        int largeur = (int)(meubleEnDeplacemement.getWidthDTO() * cellSize * zoom.getZoom());
        int hauteur = (int)(meubleEnDeplacemement.getLengthDTO() * cellSize * zoom.getZoom());

        fantomeMeuble = new JPanel(){
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
                g2d.setColor(Color.BLUE);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
                g2d.setColor(Color.YELLOW);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRect(1, 1, getWidth()-3, getHeight()-3);
            }
        };

        fantomeMeuble.setOpaque(false);
        fantomeMeuble.setSize(largeur,hauteur);

        Point gridLocation = gridPanel.getLocationOnScreen();
        Point layeredLocation = layeredPane.getLocationOnScreen();

        double worldX = meubleEnDeplacemement.getPositionMeubleDTO_X() * cellSize;
        double worldY = (controleur.getSalleDeBain().getLength() - (meubleEnDeplacemement.getPositionMeubleDTO_Y()+ meubleEnDeplacemement.getLengthDTO()))* cellSize;

        int screenX = (int)((worldX * zoom.getZoom() + zoom.getTranslateX()) +
                (gridLocation.x - layeredLocation.x));

        int screenY = (int)(worldY * zoom.getZoom() + zoom.getTranslateY()) +
                (gridLocation.y - layeredLocation.y);

        fantomeMeuble.setLocation(screenX, screenY);
        layeredPane.add(fantomeMeuble, JLayeredPane.DRAG_LAYER);
        layeredPane.repaint();

    }

    public boolean estEnCoursDeDeplacement() {
        return estEnDrag && meubleEnDeplacemement != null;
    }


}
