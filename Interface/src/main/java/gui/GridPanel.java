package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.JPanel;

public class GridPanel extends JPanel implements MouseWheelListener {

    private int CELLSIZE = 20;
    private double zoom = 1.0;
    private int offsetX = 0;
    private int offsetY = 0;
    private double translateX = 0;
    private double translateY = 0;
    private Point dragDebut;

    public GridPanel() {
        setBackground(Color.gray);

        addMouseWheelListener(this);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed (MouseEvent e){
                dragDebut = e.getPoint();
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

        for (int x = startX - (startX % CELLSIZE); x < endX; x += CELLSIZE) {
            g2.drawLine(x, startY, x, endY);
        }
        for (int y = startY - (startY % CELLSIZE); y < endY; y += CELLSIZE) {
            g2.drawLine(startX, y, endX, y);
        }
        //fin chat GPT
        g2.dispose();
    }


}
