package gui;

import Controleur.Controleur;
import Domaine.Point;
import Domaine.PolygonValidator;
import Inputs.Zoom;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class FormeIrreguliereHandler extends MouseAdapter implements MouseMotionListener, KeyListener {
    private final GridPanel gridPanel;
    private final Controleur controleur;
    private final Zoom zoom;

    private List<Point> sommets;
    private boolean modeActif;
    private Point curseurActuel;
    private boolean polygoneFerme;
    private String messageErreur;

    private static final int RAYON_POINT = 8;
    private static final int DISTANCE_FERMETURE = 3;

    public FormeIrreguliereHandler(GridPanel gridPanel, Controleur controleur, Zoom zoom) {
        this.gridPanel = gridPanel;
        this.controleur = controleur;
        this.zoom = zoom;
        this.sommets = new ArrayList<>();
        this.modeActif = false;
        this.polygoneFerme = false;
        this.messageErreur = null;
    }

    public void setModeActif(boolean actif) {
        this.modeActif = actif;
        if (!actif) {
            reinitialiser();
        }
        gridPanel.repaint();
    }

    public boolean isModeActif() {
        return modeActif;
    }

    public void reinitialiser() {
        sommets.clear();
        curseurActuel = null;
        polygoneFerme = false;
        messageErreur = null;
        gridPanel.repaint();
    }

    public void annuler() {
        setModeActif(false);
    }
    @Override
    public void mouseClicked(MouseEvent e) {
        if (!modeActif || polygoneFerme) return;

        if (e.getButton() == MouseEvent.BUTTON3) {
            if (!sommets.isEmpty()) {
                sommets.remove(sommets.size() - 1);
                messageErreur = null;
                gridPanel.repaint();
            }
            return;
        }

        if (e.getButton() == MouseEvent.BUTTON1) {
            Point cellule = convertirVersCell(e);
            if (cellule == null) return;

            Point celluleAjustee = ajusterAngleDroit(cellule);

            if (sommets.size() >= 3) {
                Point premier = sommets.get(0);


                if (celluleAjustee.getPositionX() == premier.getPositionX()&&
                        celluleAjustee.getPositionY() == premier.getPositionY()){
                    fermerPolygone();
                    return;
                }}

            sommets.add(celluleAjustee);
            messageErreur = null;
            gridPanel.repaint();
        }
    }

        @Override
        public void keyPressed(KeyEvent e){
            if (!modeActif || polygoneFerme) return;

            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                if (sommets.size() >= 3){
                    fermerPolygone();
                } else {
                    messageErreur = "il faut au moins 4 points pour fermer";
                    gridPanel.repaint();
                }
            }
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                annuler();
            }
        }



        @Override
        public void mouseMoved (MouseEvent e){
            if (!modeActif || polygoneFerme) return;

            Point celluleBrute = convertirVersCell(e);
            curseurActuel = ajusterAngleDroit(celluleBrute);
            gridPanel.repaint();
        }

        @Override
        public void mouseDragged (MouseEvent e){
        }

        private Point convertirVersCell (MouseEvent e){
            double worldX = (e.getX() - zoom.getTranslateX()) / zoom.getZoom();
            double worldY = (e.getY() - zoom.getTranslateY()) / zoom.getZoom();

            int cellSize = gridPanel.getCellsize();
            int cellX = (int) (worldX / cellSize);
            int cellYFromTop = (int) (worldY / cellSize);
            int cellY = controleur.getSalleDeBain().getLength() - 1 - cellYFromTop;

            if (cellX < 0 || cellY < 0 || cellX >= controleur.getSalleDeBain().getWitdh() || cellY >= controleur.getSalleDeBain().getLength()) {
                return null;
            }
            return new Point(cellX, cellY);
        }
    //ia
    private Point ajusterAngleDroit(Point nouveauPoint) {
        if (sommets.isEmpty()) {
            return nouveauPoint; // Premier point, pas d'ajustement
        }

        Point dernier = sommets.get(sommets.size() - 1);

        int dx = Math.abs(nouveauPoint.getPositionX() - dernier.getPositionX());
        int dy = Math.abs(nouveauPoint.getPositionY() - dernier.getPositionY());

        // Choisir l'axe dominant (celui avec la plus grande distance)
        if (dx > dy) {
            // Alignement HORIZONTAL (garder X, fixer Y)
            return new Point(nouveauPoint.getPositionX(), dernier.getPositionY());
        } else {
            // Alignement VERTICAL (garder Y, fixer X)
            return new Point(dernier.getPositionX(), nouveauPoint.getPositionY());
        }
    }



        private void fermerPolygone () {
            if (sommets.size() < 3) {
                messageErreur = "Polygone doit avoir 3 sommets";
                gridPanel.repaint();
                return;
            }

            polygoneFerme = true;
            messageErreur = null;

            appliquerForme();
        }

        private void appliquerForme () {

            if (!PolygonValidator.estValide(sommets)) {
                messageErreur = "La forme ne peut pas avoir de segment qui se crisent";
                polygoneFerme = false;
                gridPanel.repaint();
                return;
            }

            boolean ok = controleur.appliquerFormeIrreguliere(sommets);
            if (!ok) {
                messageErreur = "Erreur lors de l'application de la forme";
                polygoneFerme = false;
                gridPanel.repaint();
                return;
            }



            setModeActif(false);
        }

        public void dessiner (Graphics2D g2,int cellSize){
            if (!modeActif) return;

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (sommets.size() > 1) {
                g2.setColor(new Color(255, 215, 0));
                g2.setStroke(new BasicStroke(3));

                for (int i = 0; i < sommets.size() - 1; i++) {
                    Point p1 = sommets.get(i);
                    Point p2 = sommets.get(i + 1);

                    int x1 = p1.getPositionX() * cellSize + cellSize / 2;
                    int y1 = toPixelY(p1.getPositionY(), cellSize) + cellSize / 2;
                    int x2 = p2.getPositionX() * cellSize + cellSize / 2;
                    int y2 = toPixelY(p2.getPositionY(), cellSize) + cellSize / 2;

                    g2.drawLine(x1, y1, x2, y2);

                    dessinerDistance(g2, p1, p2, cellSize);
                }
            }

            if (!sommets.isEmpty() && curseurActuel != null && !polygoneFerme) {
                Point dernier = sommets.get(sommets.size() - 1);

                int x1 = dernier.getPositionX() * cellSize + cellSize / 2;
                int y1 = toPixelY(dernier.getPositionY(), cellSize) + cellSize / 2;
                int x2 = curseurActuel.getPositionX() * cellSize + cellSize / 2;
                int y2 = toPixelY(curseurActuel.getPositionY(), cellSize) + cellSize / 2;

                g2.setColor(new Color(255, 215, 255));
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{10.0f}, 0.0f));

                g2.drawLine(x1, y1, x2, y2);

                dessinerDistance(g2, dernier, curseurActuel, cellSize);
            }
            for (int i = 0; i < sommets.size(); i++) {
                Point p = sommets.get(i);
                int px = p.getPositionX() * cellSize + cellSize / 2;
                int py = toPixelY(p.getPositionY(), cellSize) + cellSize / 2;

                if (i == 0 && sommets.size() >= 1) {
                    g2.setColor(new Color(0, 255, 0));
                } else {
                    g2.setColor(new Color(255, 215, 0));
                }

                g2.fillOval(px - RAYON_POINT, py - RAYON_POINT, RAYON_POINT * 2, RAYON_POINT * 2);

                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(px - RAYON_POINT, py - RAYON_POINT, RAYON_POINT * 2, RAYON_POINT * 2);
            }

            dessinerInstructions(g2);
        }

    private void dessinerInstructions(Graphics2D g2) {
            String message;
            Color couleurFond;

            if (messageErreur != null) {
                message = "ERREUR:" + messageErreur;
                couleurFond = Color.RED;
            } else if (sommets.isEmpty()) {
                message = "Cliquez sur les nodes pour tracr la forme";
                couleurFond = Color.BLUE;
            } else if (sommets.size() < 3) {
                message = "ajouter au moins 4 points";
                couleurFond = Color.BLUE;
            } else {
                message = "cliquez sur point vert pour fermer";
                couleurFond = Color.GREEN;
            }

            g2.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(message);
            int textHeight = fm.getHeight();

            int x = 20;
            int y = 20;

            g2.setColor(couleurFond);
            g2.fillRoundRect(x - 10, y - 5, textWidth + 20, textHeight + 10, 10, 10);

            g2.setColor(Color.WHITE);
            g2.drawString(message, x, y + fm.getAscent());
        }

        private void dessinerDistance (Graphics2D g2, Point p1, Point p2,int cellSize){
            double distance = PolygonValidator.calculerDistance(p1, p2);

            int x1 = p1.getPositionX() * cellSize + cellSize / 2;
            int y1 = toPixelY(p1.getPositionY(), cellSize) + cellSize / 2;
            int x2 = p2.getPositionX() * cellSize + cellSize / 2;
            int y2 = toPixelY(p2.getPositionY(), cellSize) + cellSize / 2;

            int midX = (x1 + x2) / 2;
            int midY = (y1 + y2) / 2;

            String texte = String.format("%.1f", distance);

            g2.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(texte);

            g2.setColor(Color.WHITE);
            g2.fillRect(midX - textWidth / 2 - 3, midY - fm.getHeight() / 2 - 2, textWidth + 6, fm.getHeight() + 4);

            g2.setColor(Color.WHITE);
            g2.drawString(texte, midX - textWidth / 2, midY + fm.getAscent() / 2);
        }

        private int toPixelY ( int y, int cellSize){
            return (controleur.getSalleDeBain().getLength() - y - 1) * cellSize;
        }

        public List<Point> getSommets () {
            return new ArrayList<>(sommets);
        }
        public String getMessageErreur () {
            return messageErreur;
        }

        @Override
        public void keyTyped(KeyEvent e){}

        @Override
        public void keyReleased(KeyEvent e){}
    }
