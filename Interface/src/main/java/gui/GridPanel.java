/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author danga
 */

import Controleur.SalleDeBainControleur;
import Domaine.ElementMobile;
import Domaine.Nodes;
import Inputs.Zoom;
import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;


import javax.swing.*;
import java.awt.*;
import static java.awt.SystemColor.menu;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * GridPanel MVC-friendly:
 * - lit uniquement via le contrôleur et les DTO (aucune dépendance domaine)
 * - affiche la grille, les meubles, et une sélection
 * - menus contextuels: supprimer/redimensionner meuble, redimensionner pièce
 * - gère pan/zoom via Inputs.Zoom
 *
 * Convention: (0,0) logique en bas-gauche. L'affichage convertit Y.
 */
public class GridPanel extends JPanel {
    private SalleDeBainControleur controleur;
    /** Taille d’une cellule en pixels. */
    private int CELLSIZE = 50;


    /** Contrôleur (pont GUI -> domaine). */
    private final SalleDeBainControleur ctrl;

    /** Gestion du zoom/pan. */
    private final Zoom zoom;

    /** ID du meuble sélectionné (ou null). */
     private String selectedId = null;

    /** Menus contextuels. */
    private final JPopupMenu menuMeuble = new JPopupMenu();
    private final JPopupMenu menuPiece  = new JPopupMenu();
    private ElementMobile meubleSelectionne;

    public GridPanel(SalleDeBainControleur ctrl)
    {
        this.ctrl = ctrl;
        setBackground(Color.GRAY);
        this.zoom = new Zoom(this);

        buildMenus();
        installMouseHandlers();

        // Repaint automatique quand le domaine change
        ctrl.onChange(this::repaint);
    }

    /** Exposé pour d’éventuels autres contrôleurs (drag & drop). */
    public int getCellsize() { return CELLSIZE; }
    public int getSalleLength() { return controleur.getSalle().length; }
    public int getSalleWidth()  { return controleur.getSalle().width; }




    private void buildMenus() {
        // --- Menu "meuble" ---
        JMenuItem miSupprimer = new JMenuItem("Supprimer");
        miSupprimer.addActionListener(e -> {
            if (selectedId != null) {
                if (!ctrl.supprimerMeuble(selectedId)) {
                    JOptionPane.showMessageDialog(this, "Suppression refusée.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JMenuItem miResize = new JMenuItem("Redimensionner le meuble…");
        miResize.addActionListener(e -> {
            if (selectedId != null) {
                String wStr = JOptionPane.showInputDialog(this, "Nouvelle largeur (cases) :");
                if (wStr == null) return;
                String lStr = JOptionPane.showInputDialog(this, "Nouvelle longueur (cases) :");
                if (lStr == null) return;
                try {
                    int nw = Math.max(1, Integer.parseInt(wStr.trim()));
                    int nl = Math.max(1, Integer.parseInt(lStr.trim()));
                    boolean ok = ctrl.redimensionnerMeuble(selectedId, nw, nl);
                    if (!ok) {
                        JOptionPane.showMessageDialog(this, "Espace insuffisant / collision.", "Impossible", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Valeurs invalides.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        menuMeuble.add(miSupprimer);
        menuMeuble.add(miResize);

        // --- Menu "pièce" ---
        JMenuItem miResizeRoom = new JMenuItem("Redimensionner la pièce…");
        miResizeRoom.addActionListener(e -> {
            SalleDeBainDTO dto = ctrl.getSalle();
            if (dto == null) return;
            String wStr = JOptionPane.showInputDialog(this, "Nouvelle largeur (cases) :", dto.getWidth());
            if (wStr == null) return;
            String lStr = JOptionPane.showInputDialog(this, "Nouvelle longueur (cases) :", dto.getLength());
            if (lStr == null) return;
            try {
                int nw = Math.max(1, Integer.parseInt(wStr.trim()));
                int nl = Math.max(1, Integer.parseInt(lStr.trim()));
                boolean ok = ctrl.redimensionnerSalleDeBain(nw, nl);
                if (!ok) {
                    JOptionPane.showMessageDialog(this,
                            "Redimension impossible (au moins un meuble dépasserait).",
                            "Refusé", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Valeurs invalides.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        menuPiece.add(miResizeRoom);
    }

    private void installMouseHandlers()
    {


        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                //  Gérer le menu contextuel sur press (certains OS déclenchent ici)
                if (e.isPopupTrigger()) {
                    updateSelectionFromMouse(e, false);
                    if (selectedId != null) {
                        menuMeuble.show(e.getComponent(), e.getX(), e.getY());
                    } else {
                        menuPiece.show(e.getComponent(), e.getX(), e.getY());
                    }
                    return;
                }

                //  Sélection normale AU PRESS
                if (SwingUtilities.isLeftMouseButton(e)) {
                    updateSelectionFromMouse(e, true); // toggle = true
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {

                if (e.isPopupTrigger()) {
                    updateSelectionFromMouse(e, false);
                    if (selectedId != null) {
                        menuMeuble.show(e.getComponent(), e.getX(), e.getY());
                    } else {
                        menuPiece.show(e.getComponent(), e.getX(), e.getY());
                    }
                }

            }
        });

    }

    /** Convertit Y logique (0 en bas) -> Y pixel du coin supérieur d’un rectangle de hauteur h (en cellules). */
    private int toPixelYRect(int y, int h, int roomLength) {
        return (roomLength - (y + h)) * CELLSIZE;
    }

    /** Convertit Y logique (cellule) -> Y pixel coin supérieur de la cellule. */
    private int toPixelYCell(int y, int roomLength) {
        return (roomLength - y - 1) * CELLSIZE;
    }

    /** Convertit position souris -> cellule logique (x,y) avec pan/zoom et origine en bas-gauche. */
    private Point mouseToCell(int mx, int my, int roomLength) {
        double worldX = (mx - zoom.getTranslateX()) / zoom.getZoom();
        double worldY = (my - zoom.getTranslateY()) / zoom.getZoom();

        int cellX = (int) (worldX / CELLSIZE);
        int cellYFromTop = (int) (worldY / CELLSIZE);
        int cellY = roomLength - 1 - cellYFromTop;
        return new Point(cellX, cellY);
    }

    /** Met à jour la sélection en fonction de la position souris. */
    private void updateSelectionFromMouse(MouseEvent e, boolean toggle) {
        SalleDeBainDTO dto = ctrl.getSalle();
        if (dto == null) {
            selectedId = null;
            repaint();
            return;
        }
        Point cell = mouseToCell(e.getX(), e.getY(), dto.getLength());
        String hit = pickFirstHit(cell.x, cell.y, ctrl.getMeubles());

        if (toggle) {
            selectedId = (hit != null && hit.equals(selectedId)) ? null : hit;
        } else {
            selectedId = hit;
        }
        repaint();
    }

    /** Retourne l’ID du premier meuble contenant la cellule (x,y), ou null. */
    private String pickFirstHit(int cellX, int cellY, List<MeubleDTO> meubles) {
        for (MeubleDTO m : meubles) {
            int mx = m.getX();
            int my = m.getY();
            int w  = m.getLargeur();
            int l  = m.getLongueur();
            if (cellX >= mx && cellX < mx + w && cellY >= my && cellY < my + l) {
                return m.getId();
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        SalleDeBainDTO dto = ctrl.getSalle();
        Graphics2D g2 = (Graphics2D) g.create();

        // Pan/Zoom
        double z = zoom.getZoom();
        double zx = zoom.getTranslateX();
        double zy = zoom.getTranslateY();
        g2.translate(zx, zy);
        g2.scale(z, z);

        if (dto == null) {
            // Aucune salle : afficher une aide visuelle
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Aucune salle. Utilisez \"Créer Salle\".", 20, 20);
            g2.dispose();
            return;
        }

        int roomW = dto.getWidth();
        int roomL = dto.getLength();

        // Calcul des bornes visibles (pour dessiner la grille efficacement)
        int viewW = (int) (getWidth() / z);
        int viewH = (int) (getHeight() / z);
        int startX = (int) (-zx / z);
        int startY = (int) (-zy / z);
        int endX   = startX + viewW + CELLSIZE;
        int endY   = startY + viewH + CELLSIZE;

        int gridMinX = 0;
        int gridMinY = 0;
        int gridMaxX = roomW * CELLSIZE;
        int gridMaxY = roomL * CELLSIZE;

        int drawStartX = Math.max(startX - (startX % CELLSIZE), gridMinX);
        int drawStartY = Math.max(startY - (startY % CELLSIZE), gridMinY);
        int drawEndX   = Math.min(endX + CELLSIZE, gridMaxX);
        int drawEndY   = Math.min(endY + CELLSIZE, gridMaxY);

        // Grille
        g2.setColor(Color.DARK_GRAY);
        for (int x = drawStartX; x <= drawEndX; x += CELLSIZE) {
            g2.drawLine(x, 0, x, gridMaxY);
        }
        for (int y = drawStartY; y <= drawEndY; y += CELLSIZE) {
            g2.drawLine(0, y, gridMaxX, y);
        }

        // Contour de la pièce (épais)
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(6));
        g2.drawRect(0, 0, gridMaxX, gridMaxY);

        // Meubles (bleu)
        g2.setColor(Color.BLUE);
        for (MeubleDTO m : ctrl.getMeubles()) {
            int px = m.getX() * CELLSIZE;
            int py = toPixelYRect(m.getY(), m.getLongueur(), roomL);
            int w  = m.getLargeur()  * CELLSIZE;
            int h  = m.getLongueur() * CELLSIZE;
            g2.fillRect(px, py, w, h);
        }

        // Sélection (jaune)
        if (selectedId != null) {
            for (MeubleDTO m : ctrl.getMeubles()) {
                if (selectedId.equals(m.getId())) {
                    int px = m.getX() * CELLSIZE;
                    int py = toPixelYRect(m.getY(), m.getLongueur(), roomL);
                    int w  = m.getLargeur()  * CELLSIZE;
                    int h  = m.getLongueur() * CELLSIZE;
                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(px, py, w, h);
                    break;
                }
            }
        }

        int marge = CELLSIZE / 15;

        for (int x = 0; x < ctrl.getSalle().width; x++) {
            for (int y = 0; y < ctrl.getSalle().length; y++) {
                // Couleur de base : vert (libre)
                Color c = new Color(78, 198, 103);

                if (ctrl.isBufferCell(x, y)) {
                    // Zone tampon (rouge clair)
                    c = new Color(255, 180, 180);
                }
                if (ctrl.isCoreCell(x, y)) {
                    // Corps d’un meuble (rouge vif)
                    c = new Color(255, 107, 109);
                }

                int px = x * CELLSIZE;
                int py = (ctrl.getSalle().length - y - 1) * CELLSIZE; // ton toPixelYCell(y)
                g2.setColor(c);
                g2.fillRect(px + marge, py + marge, CELLSIZE - marge * 2, CELLSIZE - marge * 2);
            }
        }





        g2.dispose();
    }

    public String getSelectedId() {
        return selectedId;
    }

    public void clearSelection() {
        selectedId = null;
        repaint();
    }

    public void setMeubleHover(ElementMobile meubleHover){
        this.meubleSelectionne = meubleHover;
    }
}
