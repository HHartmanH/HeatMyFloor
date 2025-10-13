package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.JPanel;

public class GridPanel extends JPanel {

    private static final int CELLSIZE = 20;
    private int offsetX = 0;
    private int offsetY = 0;
    private Point dragDebut;

    public GridPanel() {
        setBackground(Color.gray);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed (MouseEvent e){
                dragDebut = e.getPoint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e){
                int x = e.getX();
                int y = e.getY();

                offsetX += x;
                offsetY += y;

                dragDebut = e.getPoint();
                repaint();
            }
        });
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.darkGray);
        for (int i = offsetX % CELLSIZE; i < getWidth(); i += CELLSIZE) {
            for (int j = offsetY % CELLSIZE; j < getHeight(); j += CELLSIZE) {
                g2.drawRect(i, j, CELLSIZE, CELLSIZE);
            }
        }
    }


}
