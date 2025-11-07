package gui;


import Domaine.SalleDeBain;
import Domaine.Nodes;
import Domaine.ElementMobile;
import java.awt.*;
import java.awt.event.*;
import javax.swing.JPanel;


public class GridPanel extends JPanel implements MouseWheelListener {
    private ElementMobile meubleSelectionne = null;

    private int CELLSIZE = 50;
    private double zoom = 1.0;
    private double translateX = 0;
    private double translateY = 0;
    private Point dragDebut;
    private SalleDeBain salle;

    private int toPixelYCell(int y){
        return (salle.getLength()-y-1)*CELLSIZE;
    }

    private int toPixelYRect(int y, int h){
        return(salle.getLength()-(y+h))*CELLSIZE;
    }

    public GridPanel(SalleDeBain salle) {
        this.salle = salle;
        setBackground(Color.gray);

        addMouseWheelListener(this);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed (MouseEvent e){
                dragDebut = e.getPoint();
                // Conversion des coordonnées écran → coordonnées "grille"
                double worldX = (e.getX() - translateX) / zoom;
                double worldY = (e.getY() - translateY) / zoom;

                int cellX = (int)(worldX / CELLSIZE);
                int cellYFromTop = (int)(worldY / CELLSIZE);
                int cellY = salle.getLength() - 1 - cellYFromTop; // inversion de Y

                // Vérifie si on a cliqué sur un meuble
                meubleSelectionne = null;
                for (ElementMobile m : salle.getMeubles()) {
                    int mx = m.getPosition().getPositionX();
                    int my = m.getPosition().getPositionY();
                    int w  = m.getWidth();
                    int l  = m.getLength();

                    if (cellX >= mx && cellX < mx + w && cellY >= my && cellY < my + l) {
                        meubleSelectionne = m;
                        break;
                    }
                }

                repaint(); // redessine pour afficher la sélection
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e){
                int x = e.getX() -dragDebut.x;
                int y = e.getY() -dragDebut.y;

                translateX += x;
                translateY += y;

                dragDebut = e.getPoint();
                repaint();
            }
        });

    }

    public int getCellsize(){
        return CELLSIZE;
    }


    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {

        double oldZoom = zoom;
        if  (e.getWheelRotation() < 0) {
            zoom *= 1.1;
        } else {
            zoom /= 1.1;
        }

        zoom = Math.max(0.2, Math.min(zoom, 5.0));

        double mouseX = e.getX();
        double mouseY = e.getY();

        translateX = mouseX - (mouseX - translateX) * (zoom / oldZoom);
        translateY = mouseY - (mouseY - translateY) * (zoom / oldZoom);

        repaint();

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.translate(translateX, translateY);
        g2.scale(zoom, zoom);

        g2.setColor(Color.darkGray);



        /**  Section en partie fournie par ChatGPT - 2025-10-12
         * Permet d'afficher un JMenu compatible avec le plugin Swing UI Designer
         * La logique des for loop a été prise de chat GPT
         */
        int width = (int) (getWidth() / zoom);
        int height = (int) (getHeight() / zoom);

        int startX = (int) (-translateX / zoom);
        int startY = (int) (-translateY / zoom);

        int endX = startX + width + CELLSIZE;
        int endY = startY + height + CELLSIZE;

        int gridMinX = 0;
        int gridMinY = 0;
        int gridMaxX = salle.getWidth() * CELLSIZE;
        int gridMaxY = salle.getLength() * CELLSIZE;

        int drawStartX = Math.max(startX - (startX % CELLSIZE), gridMinX);
        int drawStartY = Math.max(startY - (startY % CELLSIZE), gridMinY);
        int drawEndX   = Math.min(endX + CELLSIZE, gridMaxX);
        int drawEndY   = Math.min(endY + CELLSIZE, gridMaxY);

        for (int x = drawStartX; x < drawEndX+1; x += CELLSIZE) {
            g2.drawLine(x, 0, x, gridMaxY);
        }
        for (int y = drawStartY; y < drawEndY+1; y += CELLSIZE) {
            g2.drawLine(0, y, gridMaxX, y);
        }
        //fin chat GPT

        //Remplir les nodes de vert ou rouge selon leur occupation
        int marge = CELLSIZE / 15;

        for (int x = 0; x < salle.getWidth(); x++){
            for (int y = 0; y < salle.getLength(); y++){
                Nodes node = salle.getNode(x, y);
                if (node.isZoneDisponible()) {
                    if (node.isOccupe()) g2.setColor(Color.red);
                    else g2.setColor(Color.green);

                    int px = x * CELLSIZE;
                    int py =  toPixelYCell(y);
                    g2.fillRect(px + marge, py + marge, CELLSIZE - marge*2, CELLSIZE - marge*2);
                }
            }
        }

        //Afficher l'emplacement des meubles
        for (ElementMobile meuble : salle.getMeubles()) {
            int px = meuble.getPosition().getPositionX() * CELLSIZE;
            int py = toPixelYRect(meuble.getPosition().getPositionY(), meuble.getLength());
            int widthMeuble = meuble.getWidth()* CELLSIZE;
            int heightMeuble = meuble.getLength() * CELLSIZE;

            g2.setColor(Color.BLUE);
            g2.fillRect(px, py, widthMeuble, heightMeuble);
        }

        if (meubleSelectionne != null) {
            int px = meubleSelectionne.getPosition().getPositionX() * CELLSIZE;
            int py = toPixelYRect(meubleSelectionne.getPosition().getPositionY(),
                    meubleSelectionne.getLength());
            int w = meubleSelectionne.getWidth() * CELLSIZE;
            int h = meubleSelectionne.getLength() * CELLSIZE;

            g2.setColor(Color.YELLOW);
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(px, py, w, h);
        }

        g2.dispose();
    }
}