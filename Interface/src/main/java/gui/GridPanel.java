/**
 * @file GridPanel.java
 * @brief Panneau Swing responsable de l’affichage de la grille de la pièce, des nœuds
 *        (libres/occupés) et des meubles, avec gestion du zoom/pan et des menus contextuels.
 * Fonctionnalités principales :
 * - Rendu de la grille selon la taille de la pièce (width × length).
 * - Coloration des nœuds : vert = disponible, rouge = occupé.
 * - Affichage des meubles (rectangles bleus) et surbrillance jaune du meuble sélectionné.
 * - Sélection/désélection d’un meuble au clic gauche (toggle).
 * - Menu contextuel (clic droit) :
 *      * sur un meuble : supprimer, redimensionner le meuble.
 *      * sur la pièce (zone vide) : redimensionner la pièce.
 * - Gestion du zoom et du déplacement (pan) via {@link Inputs.Zoom}.
 * Convention d’axes :
 * - L’origine logique (0,0) de la pièce est en bas à gauche.
 * - Le rendu convertit en coordonnées écran (origine en haut à gauche) en inversant l’axe Y.
 */
package gui;

//import Domaine.Controleur;
import Domaine.Nodes;
import DomaineDTO.*;
import Inputs.ErreurLabel;
import Inputs.Zoom;
import Controleur.Controleur;
import Inputs.selectionManager;
import Domaine.Point;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GridPanel extends JPanel {

    private int CELLSIZE = 50;
    private Controleur salleDeBainCtrl;
    private Zoom zoom;
    private MeubleDTO meubleSelectionne;
    private DrainDTO  drainSelectionne;
    private MeubleDTO meubleHover;// <--- NOUVEAU
    private selectionManager selectionManager;
    private FormeIrreguliereHandler formeHandler;
    private ErreurLabel erreurLabel;

    private JPopupMenu menuMeuble;
    private JPopupMenu menuPiece;
    private JPopupMenu menuThermostat;
    private JPopupMenu menuDrain;

    private String selectedId = null;


    /**
     * @brief Convertit un indice de cellule Y (origine en bas dans la logique) en Y pixel
     *        (origine en haut pour l’affichage) pour le coin supérieur de la cellule.
     * @param y Indice Y de la cellule (0 en bas).
     * @return Position Y en pixels.
     */
    private int toPixelYCell(int y){
        return (salleDeBainCtrl.getSalleDeBain().getLength()-y-1)*CELLSIZE;
    }


    /**
     * @brief Convertit une position (y) et une hauteur (h) (en cellules) d’un meuble
     *        en position Y pixel du coin supérieur gauche du rectangle rendu.
     * @param y Position Y logique du meuble (0 en bas).
     * @param h Hauteur logique du meuble (en cellules).
     * @return Position Y en pixels.
     */
    private int toPixelYRect(int y, int h){
        return(salleDeBainCtrl.getSalleDeBain().getLength()-(y+h))*CELLSIZE;
    }



    public void setMeubleHover(MeubleDTO meubleHover){
        this.meubleHover = meubleHover;
    }

    public void setDrainSelectionne(DrainDTO drain) {
        this.drainSelectionne = drain;
    }

    public void setMeubleSelectionne(MeubleDTO m) {
        this.meubleSelectionne = m;
    }



    /**
     * @brief Constructeur : initialise l’affichage, le gestionnaire de zoom et les menus contextuels.
    //* @param salle Référence vers le modèle de pièce à rendre.
     */
    public GridPanel(Controleur salleDeBainCtrl, ErreurLabel erreurLabel) {
        this.salleDeBainCtrl = salleDeBainCtrl;
        setBackground(Color.gray);
        this.zoom = new Zoom(this);
        this.selectionManager = new selectionManager(salleDeBainCtrl, zoom,
                this);

        addMouseListener(this.selectionManager);

        this.erreurLabel = erreurLabel;

        // --- Menu popup drain (Seulement redimension du drain) ---
        menuDrain = new JPopupMenu();
        JMenuItem modifDrain = new JMenuItem("Modifer diamètre");
        modifDrain.addActionListener(e -> {
            if (drainSelectionne != null){
                String newDiam = JOptionPane.showInputDialog("Entrez le nouveau diamètre du drain :");
                if (newDiam != null){
                    try{
                        int newDiamInt = Integer.parseInt(newDiam.trim());
                        boolean ok = salleDeBainCtrl.ModifierTailleDrain(drainSelectionne.getIdDTO(), newDiamInt);
                        if (ok){
                            repaint();
                        }
                    } catch (NumberFormatException ex){
                        erreurLabel.clearErreur();
                        erreurLabel.afficherErreur("Erreur : Valeurs invalides.");
                    }
                }
            }
        });
        menuDrain.add(modifDrain);

        /** --- Menu popup meuble ---*/
        /** --- Menu popup supprimer meuble ---*/
        menuMeuble = new JPopupMenu();
        JMenuItem miSupprimer = new JMenuItem("Supprimer");
        miSupprimer.addActionListener(e -> {
            if (meubleSelectionne != null) {

                this.salleDeBainCtrl.supprimerMeubleDrain(meubleSelectionne.getIdDTO(), meubleSelectionne.getIdDTO());
                meubleSelectionne = null;
                repaint();
            }
        });
        /** --- Menu popup redimensionner meuble ---*/
        JMenuItem miResize = new JMenuItem("Redimensionner…");
        miResize.addActionListener(e -> {
            if (meubleSelectionne != null) {
                String wStr = JOptionPane.showInputDialog(this, "Nouvelle largeur (cases) :", meubleSelectionne.getWidthDTO());
                if (wStr == null) return;
                String lStr = JOptionPane.showInputDialog(this, "Nouvelle longueur (cases) :", meubleSelectionne.getLengthDTO());
                if (lStr == null) return;
                try {
                    int nw = Math.max(1, Integer.parseInt(wStr.trim()));
                    int nl = Math.max(1, Integer.parseInt(lStr.trim()));

                    //verif du redimensionnement pour pas que ca depasse la zone
                    int posX = meubleSelectionne.getPositionMeubleDTO_X();
                    int posY = meubleSelectionne.getPositionMeubleDTO_Y();
                    int roomWidth = this.salleDeBainCtrl.getSalleDeBain().getWitdh();
                    int roomLength = this.salleDeBainCtrl.getSalleDeBain().getLength();

                    if (posX + nw > roomWidth || posY + nl > roomLength){
                        erreurLabel.clearErreur();
                        erreurLabel.afficherErreur("Erreur : Hors limite");
                        return;
                    }


                    boolean ok = this.salleDeBainCtrl.redimensionnerMeuble(meubleSelectionne.getIdDTO(), nw, nl);
                    if (!ok) {
                        erreurLabel.clearErreur();
                        erreurLabel.afficherErreur("Erreur : Espace insuffisant pour cette taille");
                    } else {
                        repaint();
                    }
                } catch (NumberFormatException ex) {
                    erreurLabel.clearErreur();
                    erreurLabel.afficherErreur("Erreur : Valeurs invalides");
                }
            }
        });
        menuMeuble.add(miSupprimer);
        menuMeuble.add(miResize);

        /** --- Menu popup pièce ---*/
        menuPiece = new JPopupMenu();
        JMenuItem miResizeRoom = new JMenuItem("Redimensionner la pièce…");
        miResizeRoom.addActionListener(e -> {
            String wStr = JOptionPane.showInputDialog(this, "Nouvelle largeur (cases) :", this.salleDeBainCtrl.getSalleDeBain().getWitdh());
            if (wStr == null) return;
            String lStr = JOptionPane.showInputDialog(this, "Nouvelle longueur (cases) :", this.salleDeBainCtrl.getSalleDeBain().getLength());
            if (lStr == null) return;
            try {
                int nw = Math.max(1, Integer.parseInt(wStr.trim()));
                int nl = Math.max(1, Integer.parseInt(lStr.trim()));
                boolean ok = this.salleDeBainCtrl.redimensionnerSalleDeBain(nw, nl);
                if (!ok) {
                    erreurLabel.clearErreur();
                    erreurLabel.afficherErreur("Refusé : Redimenssion impossible (au moins un meuble dépasserait)");
                } else {
                    repaint();
                }
            } catch (NumberFormatException ex) {
                erreurLabel.clearErreur();
                erreurLabel.afficherErreur("Erreur : valeurs invalides");
            }
        });
        menuPiece.add(miResizeRoom);

        /** Gestion de la sélection et des menus contextuels */
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { handleClick(e); }
            @Override
            public void mouseReleased(MouseEvent e) { handleClick(e); }

            /**
             * @brief Gère le clic : clic droit = menu, clic gauche = (dé)sélection toggle. Aide par ChatGPT
             * @param e Événement souris.
             */
            private void handleClick(MouseEvent e) {
                // 1) Clic droit / menu contextuel : peut être déclenché sur pressed ou released selon l'OS
                if (e.isPopupTrigger()) {
                    updateSelectionFromMouse(e, false);

                    if (drainSelectionne != null) {
                        menuDrain.show(e.getComponent(), e.getX(), e.getY());
                    } else if (meubleSelectionne != null) {
                        menuMeuble.show(e.getComponent(), e.getX(), e.getY());
                    }  else {
                        menuPiece.show(e.getComponent(), e.getX(), e.getY());
                    }
                    return;
                }

                // 2) Clic gauche : on ne toggle que sur mousePressed
                if (e.getButton() == MouseEvent.BUTTON1
                        && e.getID() == MouseEvent.MOUSE_PRESSED) {
                    updateSelectionFromMouse(e, true);
                }
            }


            /**
             * @brief Convertit la position souris → cellule et met à jour la sélection.
             * @param e Événement souris.
             * @param toggle Si vrai, re-clic sur le même meuble le désélectionne.
             */
            private void updateSelectionFromMouse(MouseEvent e, boolean toggle) {
                double worldX = (e.getX() - zoom.getTranslateX()) / zoom.getZoom();
                double worldY = (e.getY() - zoom.getTranslateY()) / zoom.getZoom();
                int cellX = (int)(worldX / CELLSIZE);
                int cellYFromTop = (int)(worldY / CELLSIZE);
                int cellY = GridPanel.this.salleDeBainCtrl.getSalleDeBain().length - 1 - cellYFromTop;

                MeubleDTO nouveau = null;
                for (MeubleDTO m : GridPanel.this.salleDeBainCtrl.getListeMeubleDTO()) {
                    int mx = m.getPositionMeubleDTO_X();
                    int my = m.getPositionMeubleDTO_Y();
                    int w  = m.getWidthDTO();
                    int l  = m.getLengthDTO();
                    if (cellX >= mx && cellX < mx + w && cellY >= my && cellY < my + l) {
                        nouveau = m;
                        break;
                    }
                }

                repaint();
            }
        });
    }

    /**
     * @brief Accès à la taille d’une cellule (en pixels).
     * @return Taille de cellule en pixels.
     */
    public int getCellsize(){
        return CELLSIZE;
    }

    /**
     * Convertit une position écran X (pixels) en indice de cellule X.
     * aide chat
     */
    public int screenToNodeX(int screenX) {
        double worldX = (screenX - zoom.getTranslateX()) / zoom.getZoom();
        return (int) (worldX / CELLSIZE);
    }

    /**
     * Convertit une position écran Y (pixels) en indice de cellule Y
     * en respectant ta convention : 0 en bas de la salle.
     * aide chat
     */
    public int screenToNodeY(int screenY) {
        double worldY = (screenY - zoom.getTranslateY()) / zoom.getZoom();
        int cellYFromTop = (int) (worldY / CELLSIZE);

        int rows = salleDeBainCtrl.getSalleDeBain().getLength();
        return rows - 1 - cellYFromTop;   // inversion de l’axe Y
    }

    /**
     * @brief Rendu du panneau : applique pan/zoom, dessine la grille, les nœuds, les meubles
     *        et la bordure de sélection si présente.
     * @param g Contexte graphique fourni par Swing.
     */
    @Override
    protected void paintComponent(Graphics g)
    {
        double zoomHandler = zoom.getZoom();
        double zoomX = zoom.getTranslateX();
        double zoomY = zoom.getTranslateY();
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        /** Pan & zoom */
        g2.translate(zoom.getTranslateX(), zoom.getTranslateY());
        g2.scale(zoomHandler, zoomHandler);



        /**  Section en partie fournie par ChatGPT - 2025-10-12
         * Permet d'afficher un JMenu compatible avec le plugin Swing UI Designer
         * La logique des for loop a été prise de chat GPT
         */
        int width = (int) (getWidth() / zoomHandler);
        int height = (int) (getHeight() / zoomHandler);

        int startX = (int) (-zoomX / zoomHandler);
        int startY = (int) (-zoomY / zoomHandler);

        int endX = startX + width + CELLSIZE;
        int endY = startY + height + CELLSIZE;

        int gridMinX = 0;
        int gridMinY = 0;
        int gridMaxX = salleDeBainCtrl.getSalleDeBain().getWitdh() * CELLSIZE;
        int gridMaxY = salleDeBainCtrl.getSalleDeBain().getLength() * CELLSIZE;

        int drawStartX = Math.max(startX - (startX % CELLSIZE), gridMinX);
        int drawStartY = Math.max(startY - (startY % CELLSIZE), gridMinY);
        int drawEndX   = Math.min(endX + CELLSIZE, gridMaxX);
        int drawEndY   = Math.min(endY + CELLSIZE, gridMaxY);


        g2.setColor(Color.darkGray);

        /** grille */
    if (salleDeBainCtrl.getSalleDeBain() == null){
        g2.setColor(Color.darkGray);


        for (int x = drawStartX; x < drawEndX+1; x += CELLSIZE) {
            g2.drawLine(x, 0, x, gridMaxY);
        }
        for (int y = drawStartY; y < drawEndY+1; y += CELLSIZE) {
            g2.drawLine(0, y, gridMaxX, y);
        }}
        //fin chat GPT
//aide gpt
        List<Domaine.Point> formeIrreg = salleDeBainCtrl.getFormeIrreguliere();
        if (formeIrreg != null && formeIrreg.size() >= 3) {

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(6));

            int roomWidth = salleDeBainCtrl.getSalleDeBain().getWitdh();
            int roomLength = salleDeBainCtrl.getSalleDeBain().getLength();

            // Dessiner le bord de chaque cellule qui touche l'extérieur
            for (int x = 0; x < roomWidth; x++) {
                for (int y = 0; y < roomLength; y++) {
                    NodesDTO node = salleDeBainCtrl.getNode(x, y);
                    if (!node.isZoneDisponible()) continue;

                    int px = x * CELLSIZE;
                    int py = toPixelYCell(y);

                    // Vérifier chaque voisin - si pas disponible, dessiner le bord
                    // Gauche
                    if (x == 0 || !salleDeBainCtrl.getNode(x - 1, y).isZoneDisponible()) {
                        g2.drawLine(px, py, px, py + CELLSIZE);
                    }
                    // Droite
                    if (x == roomWidth - 1 || !salleDeBainCtrl.getNode(x + 1, y).isZoneDisponible()) {
                        g2.drawLine(px + CELLSIZE, py, px + CELLSIZE, py + CELLSIZE);
                    }
                    // Haut (y+1 dans la logique = plus haut visuellement)
                    if (y == roomLength - 1 || !salleDeBainCtrl.getNode(x, y + 1).isZoneDisponible()) {
                        g2.drawLine(px, py, px + CELLSIZE, py);
                    }
                    // Bas
                    if (y == 0 || !salleDeBainCtrl.getNode(x, y - 1).isZoneDisponible()) {
                        g2.drawLine(px, py + CELLSIZE, px + CELLSIZE, py + CELLSIZE);
                    }
                }
            }

        } else {
            // Contour rectangulaire existant
        if (salleDeBainCtrl.getFormeIrreguliere() == null){
            int contourX = (drawEndX - drawStartX) + 20;
            int contourY = (drawEndY - drawStartY) + 20;

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(15));
            g2.drawRect(drawStartX - 10, drawStartY - 10, contourX, contourY);
        }}


        //Noeuds (vert/rouge)
        int marge = CELLSIZE / 15;

        int roomWidth = salleDeBainCtrl.getSalleDeBain().getWitdh();
        int roomLength = salleDeBainCtrl.getSalleDeBain().getLength();

        for (int x = 0; x < roomWidth; x++){
            for (int y = 0; y < roomLength; y++){

                NodesDTO nodeDTO = salleDeBainCtrl.getNode(x, y);

                // Zone tampon pour pièce RÉGULIÈRE
                if (salleDeBainCtrl.getFormeIrreguliere() == null){
                    if (nodeDTO.getX() == 0 || nodeDTO.getX() == 1 || nodeDTO.getX() == 2 ||
                            nodeDTO.getX() == roomWidth - 3 ||
                            nodeDTO.getX() == roomWidth - 2 ||
                            nodeDTO.getX() == roomWidth - 1)
                    {
                        nodeDTO.setOccupe(true);
                    }

                    if (nodeDTO.getY() == 0 || nodeDTO.getY() == 1 || nodeDTO.getY() == 2 ||
                            nodeDTO.getY() == roomLength - 3 ||
                            nodeDTO.getY() == roomLength - 2 ||
                            nodeDTO.getY() == roomLength - 1)
                    {
                        nodeDTO.setOccupe(true);
                    }
                }
                // Zone tampon pour pièce IRRÉGULIÈRE (calculée visuellement seulement)
                else {
                    if (nodeDTO.isZoneDisponible() && !nodeDTO.isOccupe()) {
                        boolean procheDuBord = false;
                        final int BUFFER = 3;

                        for (int dx = -BUFFER; dx <= BUFFER && !procheDuBord; dx++) {
                            for (int dy = -BUFFER; dy <= BUFFER && !procheDuBord; dy++) {
                                int nx = x + dx;
                                int ny = y + dy;

                                if (nx < 0 || ny < 0 || nx >= roomWidth || ny >= roomLength) {
                                    procheDuBord = true;
                                } else {
                                    NodesDTO voisin = salleDeBainCtrl.getNode(nx, ny);
                                    if (voisin == null || !voisin.isZoneDisponible()) {
                                        procheDuBord = true;
                                    }
                                }
                            }
                        }

                        // Marquer visuellement comme occupé (rouge) pour l'affichage
                        if (procheDuBord) {
                            nodeDTO.setOccupe(true);
                        }
                    }
                }

                // Dessiner la cellule
                if (nodeDTO.isZoneDisponible()) {
                    if (nodeDTO.isOccupe()) g2.setColor(new Color(255, 130, 130));  // Rouge
                    else g2.setColor(new Color(145, 240, 145, 130));  // Vert

                    int px = x * CELLSIZE;
                    int py = toPixelYCell(y);
                    g2.fillRect(px + marge, py + marge, CELLSIZE - marge*2, CELLSIZE - marge*2);

                    if (salleDeBainCtrl.getFormeIrreguliere() != null){
                        g2.setColor(Color.darkGray);
                        g2.setStroke(new BasicStroke(1));
                        g2.drawRect(px, py, CELLSIZE, CELLSIZE);
                    }
                }
            }
        }

        if (salleDeBainCtrl.getFormeIrreguliere() != null){
           for (int x= 0 ; x < salleDeBainCtrl.getSalleDeBain().getWitdh(); x++){
               for (int y = 0; y < salleDeBainCtrl.getSalleDeBain().getLength(); y++){
                   NodesDTO nodeDTO = salleDeBainCtrl.getNode(x, y);
                   if (!nodeDTO.isZoneDisponible()) {
                       int px = x * CELLSIZE;
                       int py = toPixelYCell(y);

                       g2.setColor(Color.gray);
                       g2.fillRect(px,py , CELLSIZE, CELLSIZE);
                   }
               }
           }
        }


        //Meubles (rectangle bleus ou oranges si élément chauffant)
        for (MeubleDTO meuble : salleDeBainCtrl.getListeMeubleDTO()) {
            int px = meuble.getPositionMeubleDTO_X() * CELLSIZE;
            int py = toPixelYRect(meuble.getPositionMeubleDTO_Y(), meuble.getLengthDTO());
            int widthMeuble = meuble.getWidthDTO() * CELLSIZE;
            int heightMeuble = meuble.getLengthDTO() * CELLSIZE;

            if (meuble.isChauffant()){
                g2.setColor(Color.ORANGE);
            }
            else if(meuble.isThermostat()){
                g2.setColor(new Color(101, 67, 33));
            }
            else{
                g2.setColor(Color.BLUE);
            }
            g2.fillRect(px, py, widthMeuble, heightMeuble);

            DrainDTO drainCourant = null;

            for (DrainDTO drain : salleDeBainCtrl.getListeDrainDTO()){
                if (drain.getIdDTO().equals(meuble.getIdDTO())){
                    drainCourant = drain;
                }
            }

            if (drainCourant != null){

                int positionX_grille = drainCourant.getPositionDrainDTOX() * CELLSIZE;
                int positionY_grille = toPixelYRect(drainCourant.getPositionDrainDTOY(), drainCourant.getDiametreDTO());
                int diametre = drainCourant.getDiametreDTO() * CELLSIZE;
                boolean isinMur = drainCourant.isInMur();

                int positionX = positionX_grille;
                int positionY = positionY_grille;

                //Vérification s le drain est dans le mur
                if (isinMur){
                    if ("Gauche".equals(drainCourant.getDirectionMur())) {
                        positionX = px - diametre;
                    }
                    else if ("Bas".equals(drainCourant.getDirectionMur())){
                        positionY = py + (3*diametre/2);
                    }
                    else if ("Droite".equals(drainCourant.getDirectionMur())){
                        positionX = px + (3*diametre/2);
                    }
                    else{
                        positionY  =  positionY_grille - diametre;
                    }
                }
                g2.setColor(Color.BLACK);
                g2.fillOval(positionX, positionY, diametre, diametre);
            }
        }


        //Contour sélection meubles (jaune)
        if (meubleSelectionne != null) {
            for(MeubleDTO m : salleDeBainCtrl.getListeMeubleDTO()) {
                if (m.getIdDTO().equals(meubleSelectionne.getIdDTO())) {

                    int px = m.getPositionMeubleDTO_X() * CELLSIZE;
                    int py = toPixelYRect(m.getPositionMeubleDTO_Y(),
                            m.getLengthDTO());
                    int w = m.getWidthDTO() * CELLSIZE;
                    int h = m.getLengthDTO() * CELLSIZE;

                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(px, py, w, h);

                    break;
                }
            }
        }

        //Contour sélection drains (rouge)
        //Aidé par l'IA
        DrainDTO drainAAfficher = (drainSelectionne != null) ? drainSelectionne : this.selectionManager.getDrainSelectionne();
        if (drainAAfficher != null) {
            meubleSelectionne = null;
                    int px = drainAAfficher.getPositionDrainDTOX() * CELLSIZE;
                    int py = toPixelYRect(drainAAfficher.getPositionDrainDTOY(),
                            drainAAfficher.getDiametreDTO());
                    int diametre = drainAAfficher.getDiametreDTO() * CELLSIZE;

                    g2.setColor(Color.red);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawOval(px, py, diametre, diametre);
        }

        if (formeHandler != null && formeHandler.isModeActif()){
            formeHandler.dessiner(g2, CELLSIZE);
        }

        paintMembrane(g2);
        dessinerFil(g2);
        g2.dispose();
    }

    /** Rendu membrane : surface orange + cadre + points d’intersection (maillage) */
    private void paintMembrane(Graphics2D g2) {
        var mem = salleDeBainCtrl.getMembraneDTO();
        if (mem == null) return;

        var cells = mem.getCells();
        if (cells == null || cells.isEmpty()) return;

        final Color ORANGE_FILL = new Color(255, 140, 0, 47);
        final Color ORANGE_EDGE = new Color(255, 140, 0, 100);


        g2.setColor(ORANGE_FILL);

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (var c : cells) {
            int cx = c.getX(), cy = c.getY();
            int px = cx * CELLSIZE;
            int py = toPixelYCell(cy);
            g2.fillRect(px, py, CELLSIZE, CELLSIZE);

            if (cx < minX) minX = cx;
            if (cy < minY) minY = cy;
            if (cx > maxX) maxX = cx;
            if (cy > maxY) maxY = cy;
        }

        // cadre de la zone orange
        if (salleDeBainCtrl.getFormeIrreguliere() == null && minX != Integer.MAX_VALUE) {
            int bx = minX * CELLSIZE;
            int bw = (maxX - minX + 1) * CELLSIZE;
            int bh = (maxY - minY + 1) * CELLSIZE;

            g2.setColor(ORANGE_EDGE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(bx, toPixelYCell(maxY), bw, bh);
        }


        drawMembraneIntersections(g2, mem);
    }

    // Section aidee/Corrigee par ChatGPT
    /** Dessine les points (nœuds du graphe) selon spacing/offset/origin ET le mask (via cells),
     *  en respectant un bord intérieur (rim) de 3" par rapport au rectangle de la nappe,
     *  et en ne balayant QUE la zone utile (nappe hors rim) pour être plus efficace.
     */
    private void drawMembraneIntersections(Graphics2D g2, DomaineDTO.MembraneDTO mem) {
        //  paramètres maillage
        int spacing = Math.max(1, mem.getSpacing());

        // offsets normalisés
        int offX = ((mem.getOffsetX() % spacing) + spacing) % spacing;
        int offY = ((mem.getOffsetY() % spacing) + spacing) % spacing;

        //  rectangle de la membrane
        int originX = mem.getOriginX();
        int originY = mem.getOriginY();
        int memW    = mem.getMemWidth();
        int memL    = mem.getMemLength();

        // bornes inclusives du rectangle membrane
        int rx0 = originX;
        int ry0 = originY;
        int rx1 = originX + memW - 1;
        int ry1 = originY + memL - 1;

        // marge intérieure pour les nœuds , en pouces
        final int RIM = 3;

        // salle
        int W = mem.getWidth();
        int H = mem.getHeight();

        // on borne la zone balayée : membrane hors rim ∩ salle
        int x0 = Math.max(rx0 + RIM, 0);
        int y0 = Math.max(ry0 + RIM, 0);
        int x1 = Math.min(rx1 - RIM, W - 1);
        int y1 = Math.min(ry1 - RIM, H - 1);
        if (x0 > x1 || y0 > y1) return; // nappe trop petite ou hors salle


        var allowed = new java.util.HashSet<Long>();
        for (var c : mem.getCells()) {
            long key = (((long) c.getX()) << 32) | (c.getY() & 0xffffffffL);
            allowed.add(key);
        }

        g2.setColor(new Color(0, 0, 0, 255));
        int r = Math.max(2, CELLSIZE / 8);


        for (int x = x0; x <= x1; x++) {
            // condition de maillage (intersections)
            boolean onGridX = ((x - originX - offX) % spacing) == 0;
            if (!onGridX) continue;

            for (int y = y0; y <= y1; y++) {
                boolean onGridY = ((y - originY - offY) % spacing) == 0;
                if (!onGridY) continue;

                // doit être dans la surface orange
                long key = (((long) x) << 32) | (y & 0xffffffffL);
                if (!allowed.contains(key)) continue;

                int px = x * CELLSIZE + (CELLSIZE / 2) - r;
                int py = toPixelYCell(y) + (CELLSIZE / 2) - r;
                g2.fillOval(px -5, py -5, 4 * r, 4 * r);
            }
        }
    }

    public String getSelectedId() {
        return selectedId;
    }

    public void clearSelection() {
        selectedId = null;
        repaint();
    }

    public MeubleDTO getMeubleCourant() {
        return meubleSelectionne;
    }

    /**
     * @brief Permet de récupérer le drain courant sous forme de DTO
     * @return le drain courant sous forme de DTO
     */
    public DrainDTO getDrainCourant() {
        return drainSelectionne;
    }

    public void setZoom(Zoom zoom){
        this.zoom = zoom;
    }

    public void setFormeHandler(FormeIrreguliereHandler handler){
        this.formeHandler = handler;
    }

    private void dessinerFil(Graphics2D g2) {
        java.util.List<Domaine.Point> chemin = salleDeBainCtrl.getCheminFil();

        if (chemin == null || chemin.size() < 2) return;

        g2.setColor(Color.CYAN);
        g2.setStroke(new BasicStroke(2));

        for (int i = 0; i < chemin.size() - 1; i++) {
            Domaine.Point p1 = chemin.get(i);
            Domaine.Point p2 = chemin.get(i+1);

            int x1 = p1.getPositionX() * getCellsize() + (getCellsize() / 2);
            int y1 = toPixelYCell(p1.getPositionY()) + (getCellsize() / 2);

            int x2 = p2.getPositionX() * getCellsize() + (getCellsize() / 2);
            int y2 = toPixelYCell(p2.getPositionY()) + (getCellsize() / 2);

            g2.drawLine(x1, y1, x2, y2);
            g2.setStroke(new BasicStroke(20));
        }
    }
}